package edu.upc.dsa;

import edu.upc.dsa.domain.models.Usuario;
import edu.upc.dsa.domain.repository.UsuarioManager;
import edu.upc.dsa.domain.repository.UsuarioManagerImpl;
import edu.upc.dsa.exceptions.CredencialesIncorrectas;
import edu.upc.dsa.exceptions.UsuarioYaExiste;
import edu.upc.dsa.util.Cifrado;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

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
}