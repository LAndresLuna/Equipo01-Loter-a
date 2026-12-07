package dtos;

import com.mycompany.loteria_comun.enums.NombreAccion;
import com.mycompany.loteria_comun.enums.TipoMensaje;

/**
 * Evento enviado por un jugador para reclamar una jugada de puntaje.
 */
public class ReclamarAccionDTO extends MensajeDTO {

    private static final long serialVersionUID = 1L;

    private NombreAccion accion;
    private JugadorDTO jugador;

    public ReclamarAccionDTO() {
        super(TipoMensaje.RECLAMAR_ACCION);
    }

    public ReclamarAccionDTO(NombreAccion accion) {
        this(accion, null, null);
    }

    public ReclamarAccionDTO(NombreAccion accion, JugadorDTO jugador) {
        this(accion, jugador, null);
    }

    public ReclamarAccionDTO(NombreAccion accion, JugadorDTO jugador, String detalleMensaje) {
        super(TipoMensaje.RECLAMAR_ACCION, detalleMensaje);
        this.accion = accion;
        this.jugador = jugador;
    }

    public NombreAccion getAccion() {
        return accion;
    }

    public void setAccion(NombreAccion accion) {
        this.accion = accion;
    }

    public JugadorDTO getJugador() {
        return jugador;
    }

    public void setJugador(JugadorDTO jugador) {
        this.jugador = jugador;
    }
}
