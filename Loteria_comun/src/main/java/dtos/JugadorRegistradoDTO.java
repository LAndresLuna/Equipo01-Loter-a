package dtos;

import com.mycompany.loteria_comun.enums.TipoMensaje;

/**
 * Evento emitido por el servidor al confirmar el registro de un jugador con el estado inicial.
 */
public class JugadorRegistradoDTO extends MensajeDTO {

    private static final long serialVersionUID = 1L;

    private JugadorDTO jugador;
    private DominioDTO dominio;

    public JugadorRegistradoDTO() {
        super(TipoMensaje.JUGADOR_REGISTRADO);
    }

    public JugadorRegistradoDTO(JugadorDTO jugador, DominioDTO dominio) {
        this(jugador, dominio, null);
    }

    public JugadorRegistradoDTO(JugadorDTO jugador, DominioDTO dominio, String detalleMensaje) {
        super(TipoMensaje.JUGADOR_REGISTRADO, detalleMensaje);
        this.jugador = jugador;
        this.dominio = dominio;
    }

    public JugadorDTO getJugador() {
        return jugador;
    }

    public void setJugador(JugadorDTO jugador) {
        this.jugador = jugador;
    }

    public DominioDTO getDominio() {
        return dominio;
    }

    public void setDominio(DominioDTO dominio) {
        this.dominio = dominio;
    }
}
