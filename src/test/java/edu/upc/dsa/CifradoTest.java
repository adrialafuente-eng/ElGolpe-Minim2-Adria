package edu.upc.dsa;

import edu.upc.dsa.util.Cifrado;
import org.junit.Assert;
import org.junit.Test;

public class CifradoTest {

    @Test
    public void testHashConocido() {
        // valores de referencia de SHA-256
        Assert.assertEquals("03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4", Cifrado.hash("1234"));
        Assert.assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", Cifrado.hash("abc"));
    }

    @Test
    public void testHash() {
        Assert.assertEquals(64, Cifrado.hash("x").length());
        Assert.assertEquals(Cifrado.hash("secreto"), Cifrado.hash("secreto"));
        Assert.assertNotEquals(Cifrado.hash("secreto"), Cifrado.hash("Secreto"));
        // con acentos tambien funciona (UTF-8)
        Assert.assertEquals(64, Cifrado.hash("contraseña").length());
    }
}
