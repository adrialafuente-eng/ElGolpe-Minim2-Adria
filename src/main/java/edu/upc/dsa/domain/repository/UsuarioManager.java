package edu.upc.dsa.domain.repository;

import edu.upc.dsa.domain.models.Usuario;
import edu.upc.dsa.exceptions.CredencialesIncorrectas;
import edu.upc.dsa.exceptions.UsuarioNoEncontrado;
import edu.upc.dsa.exceptions.UsuarioYaExiste;

public interface UsuarioManager {

    Usuario registrar(String nombre, String email, String password) throws UsuarioYaExiste;

    Usuario login(String nombre, String password) throws CredencialesIncorrectas;

    Usuario getUsuario(int id);

    /**
     * Borra la cuenta y todo lo suyo (inventario, compras y partidas). Pide la contraseña para confirmar.
     */
    void eliminar(int id, String password) throws UsuarioNoEncontrado, CredencialesIncorrectas;

    int numUsuarios();

    void clear();
}