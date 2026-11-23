package com.mycompany.loteria_comun.enums;

/**
 * Tipos de mensaje del protocolo cliente-servidor.
 *
 * @author nafbr
 */
public enum TipoMensaje {
    // cliente-servidor
    REGISTRAR_JUGADOR, MARCAR_CASILLA, RECLAMAR_ACCION,
    // servidor -cliente
    JUGADOR_REGISTRADO, ESTADO
}
