package com.mycompany.loteria_comun.enums;

/**
 * Tipos de mensaje del protocolo cliente-servidor.
 *
 * @author nafbr
 */
public enum TipoMensaje {
    // cliente-servidor
    REGISTRAR_JUGADOR, MARCAR_CASILLA, RECLAMAR_ACCION,
    SOLICITAR_UNIRSE, APROBAR_INGRESO, RECHAZAR_INGRESO,
    // servidor -cliente
    JUGADOR_REGISTRADO, ESTADO,
    NO_DISPONIBLE, SOLICITUD_RECHAZADA, SALA_ACTUALIZADA
}
