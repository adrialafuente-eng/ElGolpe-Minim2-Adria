package edu.upc.dsa.dto;

/**
 * Cuerpo de POST /usuarios/{id}/eliminar (issue #52): la contraseña, para confirmar que quien borra la cuenta es su dueño.
 */
public class EliminarCuentaTO {
    private String password;

    public EliminarCuentaTO() {
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
