package dtos;

import com.mycompany.loteria_comun.enums.TipoMensaje;

/**
 * Solicitud para seleccionar una carta por parte de un jugador.
 */
public class SeleccionarCartaDTO extends MensajeDTO {

    private static final long serialVersionUID = 1L;

    private CartaDTO carta;
    private JugadorDTO jugador;

    public SeleccionarCartaDTO() {
    }

    public SeleccionarCartaDTO(CartaDTO carta, JugadorDTO jugador) {
        this.carta = carta;
        this.jugador = jugador;
    }

    public SeleccionarCartaDTO(TipoMensaje tipoMensaje, String detalleMensaje, CartaDTO carta, JugadorDTO jugador) {
        super(tipoMensaje, detalleMensaje);
        this.carta = carta;
        this.jugador = jugador;
    }

    public CartaDTO getCarta() {
        return carta;
    }

    public void setCarta(CartaDTO carta) {
        this.carta = carta;
    }

    public JugadorDTO getJugador() {
        return jugador;
    }

    public void setJugador(JugadorDTO jugador) {
        this.jugador = jugador;
    }
}
