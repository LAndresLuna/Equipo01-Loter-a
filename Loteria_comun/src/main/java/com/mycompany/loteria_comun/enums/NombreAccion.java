package com.mycompany.loteria_comun.enums;

/**
 * Las "jugadas" que un jugador puede reclamar.
 *
 * @author nafbr
 */
public enum NombreAccion {
    LINEA,// una fila o una columna completa
    CUATRO_ESQUINAS,
    CENTRO, // los 4 cuadros del centro
    LLENA // tabla llena: termina la partida
}
