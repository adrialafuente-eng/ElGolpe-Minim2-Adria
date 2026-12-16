package edu.upc.dsa.domain.repository;

import edu.upc.dsa.domain.models.Partida;
import edu.upc.dsa.dto.HistorialPartidaTO;
import edu.upc.dsa.dto.RankingTO;
import edu.upc.dsa.exceptions.MuseoNoEncontrado;
import edu.upc.dsa.exceptions.NivelBloqueado;
import edu.upc.dsa.exceptions.ObjetosNoDisponibles;
import edu.upc.dsa.exceptions.UsuarioNoEncontrado;

import java.util.List;
import java.util.Map;

public interface PartidaManager {

    /**
     * objetosUsados: objetoId -> cantidad usada en la partida.
     * Los niveles se juegan en orden de dificultad: NivelBloqueado si no ha ganado el museo del nivel anterior (issue #53).
     */
    Partida registrarPartida(int usuarioId, int museoId, boolean exito, int tiempoSegundos, Map<Integer, Integer> objetosUsados)
            throws UsuarioNoEncontrado, MuseoNoEncontrado, ObjetosNoDisponibles, NivelBloqueado;

    List<RankingTO> getRanking(int limite);

    /**
     * Partidas jugadas por el usuario, la mas reciente primero, con el nombre del museo (issue #51).
     */
    List<HistorialPartidaTO> getHistorial(int usuarioId) throws UsuarioNoEncontrado;

    int numPartidas();

    void clear();
}