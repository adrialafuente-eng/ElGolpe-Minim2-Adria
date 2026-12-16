package edu.upc.dsa.elgolpe.models;

/** Cos de POST /usuarios/{id}/eliminar (mateix camp que EliminarCuentaTO del servidor). */
public class EliminarCuentaRequest {
    private final String password;

    public EliminarCuentaRequest(String password) {
        this.password = password;
    }
}
