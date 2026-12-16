package edu.upc.dsa.domain.repository;

import edu.upc.dsa.domain.models.EntradaInventario;
import edu.upc.dsa.domain.models.Museo;
import edu.upc.dsa.domain.models.Partida;
import edu.upc.dsa.domain.models.Usuario;
import edu.upc.dsa.dto.HistorialPartidaTO;
import edu.upc.dsa.dto.RankingTO;
import edu.upc.dsa.exceptions.MuseoNoEncontrado;
import edu.upc.dsa.exceptions.NivelBloqueado;
import edu.upc.dsa.exceptions.ObjetosNoDisponibles;
import edu.upc.dsa.exceptions.UsuarioNoEncontrado;
import edu.upc.dsa.orm.FactorySession;
import edu.upc.dsa.orm.ORMException;
import edu.upc.dsa.orm.Session;
import org.apache.log4j.Logger;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PartidaManagerImpl implements PartidaManager {
    final static Logger logger = Logger.getLogger(PartidaManagerImpl.class);
    private static PartidaManager instance;

    private PartidaManagerImpl() {
    }

    public static PartidaManager getInstance() {
        if (instance == null) instance = new PartidaManagerImpl();
        return instance;
    }

    @Override
    public Partida registrarPartida(int usuarioId, int museoId, boolean exito, int tiempoSegundos, Map<Integer, Integer> objetosUsados)
            throws UsuarioNoEncontrado, MuseoNoEncontrado, ObjetosNoDisponibles, NivelBloqueado {
        logger.info("registrarPartida usuario " + usuarioId + ", museo " + museoId + ", exito " + exito
                + ", tiempo " + tiempoSegundos + ", objetos " + objetosUsados);
        if (tiempoSegundos < 0) {
            logger.error("tiempo invalido " + tiempoSegundos);
            throw new IllegalArgumentException("tiempo invalido");
        }

        try (Session session = FactorySession.abrir()) {
            // 1. validar todo antes de modificar nada
            Usuario u = session.obtener(Usuario.class, usuarioId);
            if (u == null) {
                logger.error("no existe el usuario " + usuarioId);
                throw new UsuarioNoEncontrado();
            }
            Museo m = MuseoManagerImpl.getInstance().getMuseo(museoId);
            if (m == null) {
                logger.error("no existe el museo " + museoId);
                throw new MuseoNoEncontrado();
            }
            Museo anterior = nivelAnterior(session, m);
            if (anterior != null && !haGanado(session, usuarioId, anterior.getId())) {
                logger.error("nivel bloqueado: el usuario " + usuarioId + " no ha ganado " + anterior.getNombre()
                        + ", no puede jugar " + m.getNombre());
                throw new NivelBloqueado();
            }
            List<EntradaInventario> inventario = session.buscar(EntradaInventario.class,
                    Collections.<String, Object>singletonMap("usuarioId", usuarioId));
            for (Map.Entry<Integer, Integer> usado : objetosUsados.entrySet()) {
                int tiene = 0;
                for (EntradaInventario e : inventario) {
                    if (e.getObjetoId() == usado.getKey()) tiene = e.getCantidad();
                }
                if (tiene < usado.getValue()) {
                    logger.error("el usuario no tiene " + usado.getValue() + " del objeto " + usado.getKey() + " (tiene " + tiene + ")");
                    throw new ObjetosNoDisponibles();
                }
            }

            // 2. modificar, todo en una transaccion
            int monedasGanadas = exito ? m.getRecompensa() : 0;
            String fecha = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            session.iniciarTransaccion();
            try {
                u.setMonedas(u.getMonedas() + monedasGanadas);
                session.actualizar(u);

                // los objetos se gastan aunque pierda; los que se quedan a 0 (o menos) desaparecen del inventario
                for (EntradaInventario e : inventario) {
                    Integer gastados = objetosUsados.get(e.getObjetoId());
                    if (gastados != null) e.setCantidad(e.getCantidad() - gastados);
                    if (e.getCantidad() <= 0) session.borrar(e);
                    else if (gastados != null) session.actualizar(e);
                }

                Partida p = session.guardar(new Partida(0, usuarioId, museoId, exito, tiempoSegundos, monedasGanadas, fecha));
                session.confirmar();
                logger.info("partida guardada: " + p);
                return p;
            } catch (ORMException e) {
                session.deshacer();
                logger.error("partida cancelada (rollback)");
                throw e;
            }
        }
    }

    @Override
    public List<RankingTO> getRanking(int limite) {
        logger.info("getRanking limite " + limite);
        try (Session session = FactorySession.abrir()) {
            // por usuario: museos distintos completados y tiempo total, solo con las partidas ganadas
            Map<Integer, FilaRanking> filas = new LinkedHashMap<>();
            for (Partida p : session.buscar(Partida.class, Collections.<String, Object>singletonMap("exito", true))) {
                FilaRanking f = filas.get(p.getUsuarioId());
                if (f == null) {
                    f = new FilaRanking(p.getUsuarioId());
                    filas.put(p.getUsuarioId(), f);
                }
                f.museos.add(p.getMuseoId());
                f.tiempoTotal += p.getTiempoSegundos();
            }

            // mas museos primero; a igualdad, menos tiempo; a igualdad, el usuario mas antiguo
            List<FilaRanking> ordenadas = new ArrayList<>(filas.values());
            ordenadas.sort((a, b) -> {
                if (a.museos.size() != b.museos.size()) return b.museos.size() - a.museos.size();
                if (a.tiempoTotal != b.tiempoTotal) return Integer.compare(a.tiempoTotal, b.tiempoTotal);
                return Integer.compare(a.usuarioId, b.usuarioId);
            });

            List<RankingTO> ranking = new ArrayList<>();
            for (FilaRanking f : ordenadas) {
                if (ranking.size() >= limite) break;
                String nombre = session.obtener(Usuario.class, f.usuarioId).getNombre();
                ranking.add(new RankingTO(ranking.size() + 1, nombre, f.museos.size(), f.tiempoTotal));
            }
            return ranking;
        }
    }

    /**
     * El museo justo anterior en dificultad (el de dificultad mas alta por debajo de la de m).
     * null si m es el primer nivel. A igual dificultad, el de id menor va antes.
     */
    private Museo nivelAnterior(Session session, Museo m) {
        Museo anterior = null;
        for (Museo otro : session.listar(Museo.class)) {
            if (antes(otro, m) && (anterior == null || antes(anterior, otro))) anterior = otro;
        }
        return anterior;
    }

    private boolean antes(Museo a, Museo b) {
        if (a.getDificultad() != b.getDificultad()) return a.getDificultad() < b.getDificultad();
        return a.getId() < b.getId();
    }

    private boolean haGanado(Session session, int usuarioId, int museoId) {
        Map<String, Object> filtros = new HashMap<>();
        filtros.put("usuarioId", usuarioId);
        filtros.put("museoId", museoId);
        filtros.put("exito", true);
        return !session.buscar(Partida.class, filtros).isEmpty();
    }

    @Override
    public List<HistorialPartidaTO> getHistorial(int usuarioId) throws UsuarioNoEncontrado {
        logger.info("getHistorial usuario " + usuarioId);
        try (Session session = FactorySession.abrir()) {
            if (session.obtener(Usuario.class, usuarioId) == null) {
                logger.error("no existe el usuario " + usuarioId);
                throw new UsuarioNoEncontrado();
            }
            // nombres de los museos de una vez (son pocos), para no hacer una consulta por partida
            Map<Integer, String> nombresMuseo = new HashMap<>();
            for (Museo m : session.listar(Museo.class)) nombresMuseo.put(m.getId(), m.getNombre());

            List<Partida> partidas = session.buscar(Partida.class,
                    Collections.<String, Object>singletonMap("usuarioId", usuarioId));
            // la mas reciente primero (el id crece con cada partida)
            partidas.sort((a, b) -> Integer.compare(b.getId(), a.getId()));

            List<HistorialPartidaTO> historial = new ArrayList<>();
            for (Partida p : partidas) historial.add(new HistorialPartidaTO(p, nombresMuseo.get(p.getMuseoId())));
            logger.info("getHistorial retorna " + historial.size() + " partidas");
            return historial;
        }
    }

    @Override
    public int numPartidas() {
        try (Session session = FactorySession.abrir()) {
            return session.contar(Partida.class);
        }
    }

    @Override
    public void clear() {
        logger.info("clear partidas");
        try (Session session = FactorySession.abrir()) {
            // la tabla museo no se toca
            session.borrarTodo(Partida.class);
            session.reiniciarId(Partida.class);
        }
    }

    /** Datos de un usuario para el ranking. */
    private static class FilaRanking {
        final int usuarioId;
        final Set<Integer> museos = new HashSet<>();
        int tiempoTotal = 0;

        FilaRanking(int usuarioId) {
            this.usuarioId = usuarioId;
        }
    }
}
