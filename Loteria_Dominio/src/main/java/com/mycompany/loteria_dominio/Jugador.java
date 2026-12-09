package com.mycompany.loteria_dominio;

/**
 * Clase jugador
 *
 * @author nafbr
 */
class Jugador {

    private final long id;
    private final String nombre;
    private final String imagen;
    private boolean activo = true;
    private boolean ganador;
    private final DetalleJugador detalle;

    public Jugador(long id, String nombre, String imagen, Carta carta) {
        this(id, nombre, imagen, carta, true);
    }

    public Jugador(long id, String nombre, String imagen, Carta carta, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.imagen = imagen;
        this.activo = activo;
        this.detalle = new DetalleJugador(carta);
    }

    public boolean marcarCasilla(long idCasilla, Tarjeta t) {
        return detalle.marcarCasilla(idCasilla, t);
    }

    /**
     * Intenta reclamar la acción. Funciona si nadie la ha ganado y la carta
     * cumple la jugada. (En el diagrama devuelve void; boolean permite que
     * Partida sepa si procedió.)
     */
    public boolean reclamarAccion(Accion a) {
        if (a.isRealized() || !detalle.getCarta().validarPosicionCasillas(a.getNombre())) {
            return false;
        }
        a.setRealizada();
        detalle.sumarPuntaje(a.getPuntaje());
        return true;
    }

    public void setGanador() {
        ganador = true;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public void activarJugador() {
        this.activo = true;
    }

    public long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getImagen() {
        return imagen;
    }

    public boolean isActivo() {
        return activo;
    }

    public boolean isGanador() {
        return ganador;
    }

    public DetalleJugador getDetalle() {
        return detalle;
    }
}
