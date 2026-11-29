package com.mycompany.MVCJugarTurno;

import dominio.Casilla;

/**
 * Interfaz de salida del MVC Jugar Turno como Fuente de Conocimiento hacia el Blackboard remoto.
 *
 * <p>Aplica el Principio de Inversión de Dependencias (DIP): permite que {@link ControlTablero}
 * despache acciones del jugador sin acoplarse a detalles de red, serialización ni al
 * Mecanismo de Comunicación.
 */
public interface IEnviadorAccionesMVC {

    /**
     * Envía al Blackboard la intención de marcar una casilla.
     *
     * @param casilla casilla seleccionada por el jugador
     */
    void enviarMarcarCasilla(Casilla casilla);

    /**
     * Envía al Blackboard la intención de reclamar una acción/patrón de puntaje.
     *
     * @param nombreAccion nombre de la acción a reclamar
     */
    void enviarReclamarAccion(String nombreAccion);

    /**
     * Registra al jugador local y su endpoint de retorno ante el servidor Blackboard.
     *
     * @param ipRetorno IP local donde escucha el receptor del cliente
     * @param puertoRetorno puerto local donde escucha el receptor del cliente
     */
    void registrarJugador(String ipRetorno, int puertoRetorno);

    /**
     * Cierra o libera la conexión de red asociada a esta fuente de conocimiento.
     */
    void desconectar();
}
