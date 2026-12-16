package edu.upc.dsa.elgolpe.models;

/** Una partida de GET /usuarios/{id}/partidas (mateixos camps que HistorialPartidaTO del servidor). */
public class PartidaHistorial {
    private int id;
    private int museoId;
    private String museo;
    private boolean exito;
    private int tiempoSegundos;
    private int monedasGanadas;
    private String fecha;

    public int getId() {
        return id;
    }

    public int getMuseoId() {
        return museoId;
    }

    public String getMuseo() {
        return museo;
    }

    public boolean isExito() {
        return exito;
    }

    public int getTiempoSegundos() {
        return tiempoSegundos;
    }

    public int getMonedasGanadas() {
        return monedasGanadas;
    }

    public String getFecha() {
        return fecha;
    }
}
