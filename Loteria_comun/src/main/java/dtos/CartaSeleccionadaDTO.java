package dtos;

import com.mycompany.loteria_comun.enums.TipoMensaje;

/**
 * Notificación de carta seleccionada por un jugador.
 */
public class CartaSeleccionadaDTO extends MensajeDTO {

    private static final long serialVersionUID = 1L;

    private CartaDTO carta;
    private Long idJugador;

    public CartaSeleccionadaDTO() {
    }

    public CartaSeleccionadaDTO(CartaDTO carta, Long idJugador) {
        this.carta = carta;
        this.idJugador = idJugador;
    }

    public CartaSeleccionadaDTO(TipoMensaje tipoMensaje, String detalleMensaje, CartaDTO carta, Long idJugador) {
        super(tipoMensaje, detalleMensaje);
        this.carta = carta;
        this.idJugador = idJugador;
    }

    public CartaDTO getCarta() {
        return carta;
    }

    public void setCarta(CartaDTO carta) {
        this.carta = carta;
    }

    public Long getIdJugador() {
        return idJugador;
    }

    public void setIdJugador(Long idJugador) {
        this.idJugador = idJugador;
    }
}
