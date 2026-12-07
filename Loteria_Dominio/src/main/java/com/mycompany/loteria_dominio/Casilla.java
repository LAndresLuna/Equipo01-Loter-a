package com.mycompany.loteria_dominio;

import com.mycompany.loteria_comun.enums.NombreTarjeta;

/**
 * Un cuadro de la carta de un jugador. Guarda su tarjeta, su posición y si ya
 * está marcado.
 *
 * @author nafbr
 */
class Casilla {

    private final Tarjeta tarjeta;
    private final int fila;
    private final int columna;
    private boolean marcada;

    public Casilla(Tarjeta tarjeta, int fila, int columna) {
        this.tarjeta = tarjeta;
        this.fila = fila;
        this.columna = columna;
    }

    /**
     * ¿Esta casilla corresponde a la tarjeta dada?
     */
    public boolean validarCasilla(Tarjeta t) {
        return tarjeta.equals(t);
    }

    /**
     * Marca la casilla si corresponde a la tarjeta dada y aún no estaba marcada.
     */
    public boolean marcar(Tarjeta tarjeta) {
        if (marcada || !validarCasilla(tarjeta)) {
            return false;
        }
        marcada = true;
        return true;
    }

    /**
     * El id de una casilla es el número de su tarjeta (no se repite dentro de
     * una carta).
     */
    public long getNumero() {
        return tarjeta.getNumero();
    }

    public NombreTarjeta getNombre() {
        return tarjeta.getNombre();
    }

    public String getImagen() {
        return tarjeta.getImagen();
    }

    public Tarjeta getTarjeta() {
        return tarjeta;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    public boolean isMarcada() {
        return marcada;
    }
}
