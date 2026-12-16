package edu.upc.dsa;

import edu.upc.dsa.domain.models.Usuario;
import edu.upc.dsa.domain.repository.PartidaManagerImpl;
import edu.upc.dsa.domain.repository.TiendaManager;
import edu.upc.dsa.domain.repository.TiendaManagerImpl;
import edu.upc.dsa.domain.repository.UsuarioManager;
import edu.upc.dsa.domain.repository.UsuarioManagerImpl;
import edu.upc.dsa.exceptions.CredencialesIncorrectas;
import edu.upc.dsa.exceptions.UsuarioNoEncontrado;
import edu.upc.dsa.exceptions.UsuarioYaExiste;
import edu.upc.dsa.util.Cifrado;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;

public class UsuarioManagerImplTest {
    UsuarioManager um;

    @Before
    public void setUp() throws Exception {
        um = UsuarioManagerImpl.getInstance();
        um.registrar("vera", "vera@mail.com", "1234");
    }

    @After
    public void tearDown() {
        um.clear();
    }

    @Test
    public void testRegistrar() throws Exception {
        Usuario u = um.registrar("nico", "nico@mail.com", "abcd");
        Assert.assertEquals(2, u.getId());
        Assert.assertEquals(100, u.getMonedas());
        Assert.assertEquals(2, um.numUsuarios());
        Assert.assertThrows(UsuarioYaExiste.class, () -> um.registrar("vera", "otro@mail.com", "x"));
    }

    @Test
    public void testLogin() throws Exception {
        Usuario u = um.login("vera", "1234");
        Assert.assertEquals("vera@mail.com", u.getEmail());
        Assert.assertThrows(CredencialesIncorrectas.class, () -> um.login("vera", "mala"));
        Assert.assertThrows(CredencialesIncorrectas.class, () -> um.login("nadie", "1234"));
    }

    @Test
    public void testUsuarioPersiste() throws Exception {
        Usuario nuevo = um.registrar("nico", "nico@mail.com", "abcd");
        Usuario leido = um.getUsuario(nuevo.getId());
        Assert.assertNotNull(leido);
        Assert.assertEquals("nico", leido.getNombre());
        Assert.assertEquals("nico@mail.com", leido.getEmail());
        Assert.assertEquals(100, leido.getMonedas());
    }

    @Test
    public void testPasswordCifrada() throws Exception {
        // en la BD no esta la contraseña, sino su hash SHA-256 (64 caracteres)
        Usuario leido = um.getUsuario(um.registrar("nico", "nico@mail.com", "abcd").getId());
        Assert.assertNotEquals("abcd", leido.getPassword());
        Assert.assertEquals(64, leido.getPassword().length());
        Assert.assertEquals(Cifrado.hash("abcd"), leido.getPassword());
        // y con la contraseña normal se puede entrar
        Assert.assertEquals("nico", um.login("nico", "abcd").getNombre());
    }

    @Test
    public void testEliminar() throws Exception {
        // nico compra un objeto y juega una partida: al borrar la cuenta se tiene que ir todo
        Usuario nico = um.registrar("nico", "nico@mail.com", "abcd");
        TiendaManager tm = TiendaManagerImpl.getInstance();
        tm.comprar(nico.getId(), 1, 1);
        PartidaManagerImpl.getInstance().registrarPartida(nico.getId(), 1, true, 60, new HashMap<>());

        um.eliminar(nico.getId(), "abcd");

        Assert.assertNull(um.getUsuario(nico.getId()));
        Assert.assertEquals(1, um.numUsuarios());
        Assert.assertThrows(UsuarioNoEncontrado.class, () -> tm.getInventario(nico.getId()));
        Assert.assertThrows(CredencialesIncorrectas.class, () -> um.login("nico", "abcd"));
        // vera no se toca
        Assert.assertEquals("vera", um.login("vera", "1234").getNombre());
        // y el nombre vuelve a estar libre
        Assert.assertNotNull(um.registrar("nico", "nico@mail.com", "nueva"));
    }

    @Test
    public void testEliminarErrores() throws Exception {
        Usuario vera = um.login("vera", "1234");
        Assert.assertThrows(CredencialesIncorrectas.class, () -> um.eliminar(vera.getId(), "mala"));
        Assert.assertThrows(CredencialesIncorrectas.class, () -> um.eliminar(vera.getId(), null));
        Assert.assertThrows(UsuarioNoEncontrado.class, () -> um.eliminar(99, "1234"));
        // con la contraseña mal no se borra nada
        Assert.assertEquals(1, um.numUsuarios());
    }
}
