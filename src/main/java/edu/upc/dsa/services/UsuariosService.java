package edu.upc.dsa.services;

import edu.upc.dsa.domain.models.Compra;
import edu.upc.dsa.domain.models.EntradaInventario;
import edu.upc.dsa.domain.models.Objeto;
import edu.upc.dsa.domain.models.Partida;
import edu.upc.dsa.domain.models.Usuario;
import edu.upc.dsa.domain.repository.PartidaManager;
import edu.upc.dsa.domain.repository.PartidaManagerImpl;
import edu.upc.dsa.domain.repository.TiendaManager;
import edu.upc.dsa.domain.repository.TiendaManagerImpl;
import edu.upc.dsa.domain.repository.UsuarioManager;
import edu.upc.dsa.domain.repository.UsuarioManagerImpl;
import edu.upc.dsa.dto.CompraRespuestaTO;
import edu.upc.dsa.dto.CompraTO;
import edu.upc.dsa.dto.DevolucionRespuestaTO;
import edu.upc.dsa.dto.DevolucionTO;
import edu.upc.dsa.dto.EliminarCuentaTO;
import edu.upc.dsa.dto.HistorialPartidaTO;
import edu.upc.dsa.dto.InventarioTO;
import edu.upc.dsa.dto.LoginTO;
import edu.upc.dsa.dto.ObjetoUsadoTO;
import edu.upc.dsa.dto.PartidaRespuestaTO;
import edu.upc.dsa.dto.PartidaTO;
import edu.upc.dsa.dto.RegistroTO;
import edu.upc.dsa.dto.UsuarioTO;
import edu.upc.dsa.exceptions.CredencialesIncorrectas;
import edu.upc.dsa.exceptions.MonedasInsuficientes;
import edu.upc.dsa.exceptions.MuseoNoEncontrado;
import edu.upc.dsa.exceptions.NivelBloqueado;
import edu.upc.dsa.exceptions.ObjetoNoEncontrado;
import edu.upc.dsa.exceptions.ObjetosNoDisponibles;
import edu.upc.dsa.exceptions.UsuarioNoEncontrado;
import edu.upc.dsa.exceptions.UsuarioYaExiste;
import edu.upc.dsa.util.Validador;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

import javax.ws.rs.*;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Api(value = "/elgolpe/usuarios", description = "Registre i login d'usuaris")
@Path("/elgolpe/usuarios")
public class UsuariosService {

    private UsuarioManager um;
    private TiendaManager tm;
    private PartidaManager pm;

    public UsuariosService() {
        this.um = UsuarioManagerImpl.getInstance();
        this.tm = TiendaManagerImpl.getInstance();
        this.pm = PartidaManagerImpl.getInstance();
    }

    @POST
    @Path("/registro")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @ApiOperation(value = "Crear una cuenta nueva")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Usuario creado", response = UsuarioTO.class),
            @ApiResponse(code = 400, message = "Falta algun campo o no es valido (el motivo va en el cuerpo)"),
            @ApiResponse(code = 409, message = "Ya existe un usuario con ese nombre")
    })
    public Response registro(RegistroTO r) {
        if (r == null) return error400("Faltan los datos");
        String error = Validador.primerError(
                Validador.validarNombre(r.getNombre()),
                Validador.validarEmail(r.getEmail()),
                Validador.validarPassword(r.getPassword()));
        if (error != null) return error400(error);
        try {
            Usuario u = um.registrar(r.getNombre(), r.getEmail(), r.getPassword());
            return Response.status(201).entity(new UsuarioTO(u)).build();
        } catch (UsuarioYaExiste e) {
            return Response.status(409).build();
        }
    }

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @ApiOperation(value = "Iniciar sesion")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Login correcto", response = UsuarioTO.class),
            @ApiResponse(code = 400, message = "Falta el nombre o la password"),
            @ApiResponse(code = 401, message = "Nombre o password incorrectos")
    })
    public Response login(LoginTO l) {
        if (l == null || vacio(l.getNombre()) || vacio(l.getPassword())) {
            return error400("Falta el nombre o la contraseña");
        }
        try {
            Usuario u = um.login(l.getNombre(), l.getPassword());
            return Response.status(200).entity(new UsuarioTO(u)).build();
        } catch (CredencialesIncorrectas e) {
            return Response.status(401).build();
        }
    }

    // POST y no DELETE: Grizzly rechaza (400) un DELETE con cuerpo, y la contraseña tiene que ir en el cuerpo, no en la URL
    @POST
    @Path("/{id}/eliminar")
    @Consumes(MediaType.APPLICATION_JSON)
    @ApiOperation(value = "Eliminar la cuenta (con su inventario, compras y partidas)",
            notes = "Hay que enviar la contraseña para confirmar")
    @ApiResponses(value = {
            @ApiResponse(code = 204, message = "Cuenta eliminada"),
            @ApiResponse(code = 400, message = "Falta la contraseña"),
            @ApiResponse(code = 401, message = "Contraseña incorrecta"),
            @ApiResponse(code = 404, message = "No existe el usuario")
    })
    public Response eliminar(@PathParam("id") int id, EliminarCuentaTO e) {
        if (e == null || vacio(e.getPassword())) return error400("Falta la contraseña");
        try {
            um.eliminar(id, e.getPassword());
            return Response.status(204).build();
        } catch (UsuarioNoEncontrado ex) {
            return Response.status(404).build();
        } catch (CredencialesIncorrectas ex) {
            return Response.status(401).build();
        }
    }

    @POST
    @Path("/{id}/compras")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @ApiOperation(value = "Comprar un objeto de la tienda")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Compra realizada", response = CompraRespuestaTO.class),
            @ApiResponse(code = 400, message = "Falta el objetoId o la cantidad no es valida"),
            @ApiResponse(code = 402, message = "Monedas insuficientes"),
            @ApiResponse(code = 404, message = "No existe el usuario o el objeto")
    })
    public Response comprar(@PathParam("id") int id, CompraTO c) {
        if (c == null || c.getObjetoId() == null) return error400("Falta el objeto");
        String error = Validador.validarCantidad(c.getCantidad());
        if (error != null) return error400(error);
        try {
            Compra compra = tm.comprar(id, c.getObjetoId(), c.getCantidad());
            int monedas = um.getUsuario(id).getMonedas();
            return Response.status(201).entity(new CompraRespuestaTO(compra, monedas)).build();
        } catch (UsuarioNoEncontrado | ObjetoNoEncontrado e) {
            return Response.status(404).build();
        } catch (MonedasInsuficientes e) {
            return Response.status(402).build();
        }
    }

    @POST
    @Path("/{id}/devoluciones")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @ApiOperation(value = "Devolver objetos del inventario a la tienda")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Devolucion realizada", response = DevolucionRespuestaTO.class),
            @ApiResponse(code = 400, message = "Falta el objetoId o la cantidad no es valida"),
            @ApiResponse(code = 404, message = "No existe el usuario o el objeto"),
            @ApiResponse(code = 409, message = "El usuario no tiene tantas unidades de ese objeto")
    })
    public Response devolver(@PathParam("id") int id, DevolucionTO d) {
        if (d == null || d.getObjetoId() == null || d.getCantidad() <= 0) {
            return Response.status(400).build();
        }
        try {
            int devueltas = tm.devolver(id, d.getObjetoId(), d.getCantidad());
            int monedas = um.getUsuario(id).getMonedas();
            return Response.status(201).entity(new DevolucionRespuestaTO(d.getObjetoId(), d.getCantidad(), devueltas, monedas)).build();
        } catch (UsuarioNoEncontrado | ObjetoNoEncontrado e) {
            return Response.status(404).build();
        } catch (ObjetosNoDisponibles e) {
            return Response.status(409).build();
        }
    }

    @GET
    @Path("/{id}/inventario")
    @Produces(MediaType.APPLICATION_JSON)
    @ApiOperation(value = "Ver el inventario de un usuario")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Inventario del usuario", response = InventarioTO.class, responseContainer = "List"),
            @ApiResponse(code = 404, message = "No existe el usuario")
    })
    public Response getInventario(@PathParam("id") int id) {
        try {
            List<InventarioTO> lista = new ArrayList<>();
            for (EntradaInventario e : tm.getInventario(id)) {
                Objeto o = tm.getObjeto(e.getObjetoId());
                lista.add(new InventarioTO(e.getObjetoId(), o.getNombre(), e.getCantidad()));
            }
            GenericEntity<List<InventarioTO>> entity = new GenericEntity<List<InventarioTO>>(lista) {};
            return Response.status(200).entity(entity).build();
        } catch (UsuarioNoEncontrado e) {
            return Response.status(404).build();
        }
    }

    @GET
    @Path("/{id}/partidas")
    @Produces(MediaType.APPLICATION_JSON)
    @ApiOperation(value = "Historial de partidas de un usuario (la mas reciente primero)")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Partidas del usuario (lista vacia si no ha jugado)", response = HistorialPartidaTO.class, responseContainer = "List"),
            @ApiResponse(code = 404, message = "No existe el usuario")
    })
    public Response getHistorial(@PathParam("id") int id) {
        try {
            List<HistorialPartidaTO> historial = pm.getHistorial(id);
            GenericEntity<List<HistorialPartidaTO>> entity = new GenericEntity<List<HistorialPartidaTO>>(historial) {};
            return Response.status(200).entity(entity).build();
        } catch (UsuarioNoEncontrado e) {
            return Response.status(404).build();
        }
    }

    @POST
    @Path("/{id}/partidas")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @ApiOperation(value = "Guardar el resultado de una partida",
            notes = "Los niveles se juegan en orden de dificultad: hay que haber ganado el museo del nivel anterior")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Partida guardada", response = PartidaRespuestaTO.class),
            @ApiResponse(code = 400, message = "Falta museoId o exito, o los datos no son validos"),
            @ApiResponse(code = 403, message = "Nivel bloqueado: no ha ganado el museo del nivel anterior"),
            @ApiResponse(code = 404, message = "No existe el usuario o el museo"),
            @ApiResponse(code = 409, message = "El usuario no tiene los objetos usados")
    })
    public Response registrarPartida(@PathParam("id") int id, PartidaTO p) {
        if (p == null || p.getMuseoId() == null || p.getExito() == null || p.getTiempoSegundos() < 0) {
            return Response.status(400).build();
        }
        // juntamos los objetos usados: objetoId -> cantidad total
        HashMap<Integer, Integer> usados = new HashMap<>();
        if (p.getObjetosUsados() != null) {
            for (ObjetoUsadoTO o : p.getObjetosUsados()) {
                if (o.getCantidad() <= 0) return Response.status(400).build();
                Integer antes = usados.get(o.getObjetoId());
                usados.put(o.getObjetoId(), (antes == null ? 0 : antes) + o.getCantidad());
            }
        }
        try {
            Partida partida = pm.registrarPartida(id, p.getMuseoId(), p.getExito(), p.getTiempoSegundos(), usados);
            int monedas = um.getUsuario(id).getMonedas();
            PartidaRespuestaTO r = new PartidaRespuestaTO(partida.getId(), partida.isExito(), partida.getMonedasGanadas(), monedas);
            return Response.status(201).entity(r).build();
        } catch (UsuarioNoEncontrado | MuseoNoEncontrado e) {
            return Response.status(404).build();
        } catch (ObjetosNoDisponibles e) {
            return Response.status(409).build();
        } catch (NivelBloqueado e) {
            return Response.status(403).build();
        }
    }

    /** 400 con el motivo en texto, para que la web y Android lo puedan mostrar. */
    private Response error400(String motivo) {
        return Response.status(400).entity(motivo).type(MediaType.TEXT_PLAIN + ";charset=UTF-8").build();
    }

    private boolean vacio(String s) {
        return s == null || s.trim().isEmpty();
    }
}