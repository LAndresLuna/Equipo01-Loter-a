package com.mycompany.loteria_dominio;

/**
 * Lo que cambia durante la partida para un jugador: su carta y su puntaje.
 *
 * @author nafbr
 */
public class DetalleJugador {

    private int puntaje;
    private final Carta carta;

    public DetalleJugador(Carta carta) {
        this.carta = carta;
    }

    public boolean marcarCasilla(long id, Tarjeta t) {
        return carta.marcarCasilla(id, t);
    }

    public void sumarPuntaje(int puntos) {
        puntaje += puntos;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public Carta getCarta() {
        return carta;
    }
}
