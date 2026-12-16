package edu.upc.dsa.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Cifrado de contraseñas (issue #48). En la base de datos se guarda el hash, nunca la contraseña.
 * SHA-256 viene con Java, no hace falta ninguna libreria.
 */
public class Cifrado {

    private Cifrado() {
    }

    /**
     * Devuelve el hash SHA-256 del texto en hexadecimal: siempre 64 caracteres.
     * El mismo texto da siempre el mismo hash, asi el login puede comparar hashes.
     */
    public static String hash(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // no pasa nunca: todas las versiones de Java tienen SHA-256
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }
}
