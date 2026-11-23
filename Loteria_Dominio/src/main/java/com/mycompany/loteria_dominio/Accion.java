package com.mycompany.loteria_dominio;

import com.mycompany.loteria_comun.enums.NombreAccion;

/**
 * Una jugada reclamable de la partida. La gana el primero que la reclame.
 *
 * @author nafbr
 */
public class Accion {

    private final NombreAccion nombre;
    private final int puntaje;
    private boolean realizada;

    public Accion(NombreAccion nombre, int puntaje) {
        this.nombre = nombre;
        this.puntaje = puntaje;
    }

    public NombreAccion getNombre() {
        return nombre;
    }

    public Integer getPuntaje() {
        return puntaje;
    }

    public boolean isRealized() {
        return realizada;
    }

    public void setRealizada() {
        realizada = true;
    }
}
