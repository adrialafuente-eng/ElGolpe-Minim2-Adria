package edu.upc.dsa.dto;

import edu.upc.dsa.domain.models.Partida;

/**
 * Una partida del historial de un usuario (GET /usuarios/{id}/partidas, issue #51).
 * Lleva el nombre del museo para que el cliente no tenga que pedirlo aparte.
 */
public class HistorialPartidaTO {
    private int id;
    private int museoId;
    private String museo;
    private boolean exito;
    private int tiempoSegundos;
    private int monedasGanadas;
    private String fecha;

    public HistorialPartidaTO() {
    }

    public HistorialPartidaTO(Partida p, String museo) {
        this.id = p.getId();
        this.museoId = p.getMuseoId();
        this.museo = museo;
        this.exito = p.isExito();
        this.tiempoSegundos = p.getTiempoSegundos();
        this.monedasGanadas = p.getMonedasGanadas();
        this.fecha = p.getFecha();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMuseoId() {
        return museoId;
    }

    public void setMuseoId(int museoId) {
        this.museoId = museoId;
    }

    public String getMuseo() {
        return museo;
    }

    public void setMuseo(String museo) {
        this.museo = museo;
    }

    public boolean isExito() {
        return exito;
    }

    public void setExito(boolean exito) {
        this.exito = exito;
    }

    public int getTiempoSegundos() {
        return tiempoSegundos;
    }

    public void setTiempoSegundos(int tiempoSegundos) {
        this.tiempoSegundos = tiempoSegundos;
    }

    public int getMonedasGanadas() {
        return monedasGanadas;
    }

    public void setMonedasGanadas(int monedasGanadas) {
        this.monedasGanadas = monedasGanadas;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }
}
