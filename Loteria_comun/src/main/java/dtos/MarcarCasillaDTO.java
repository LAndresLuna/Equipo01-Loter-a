package dtos;

import com.mycompany.loteria_comun.enums.TipoMensaje;

/**
 * Evento enviado por un jugador para intentar marcar una casilla de su carta.
 */
public class MarcarCasillaDTO extends MensajeDTO {

    private static final long serialVersionUID = 1L;

    private CasillaDTO casilla;
    private JugadorDTO jugador;

    public MarcarCasillaDTO() {
        super(TipoMensaje.MARCAR_CASILLA);
    }

    public MarcarCasillaDTO(CasillaDTO casilla) {
        this(casilla, null, null);
    }

    public MarcarCasillaDTO(CasillaDTO casilla, JugadorDTO jugador) {
        this(casilla, jugador, null);
    }

    public MarcarCasillaDTO(CasillaDTO casilla, JugadorDTO jugador, String detalleMensaje) {
        super(TipoMensaje.MARCAR_CASILLA, detalleMensaje);
        this.casilla = casilla;
        this.jugador = jugador;
    }

    public CasillaDTO getCasilla() {
        return casilla;
    }

    public void setCasilla(CasillaDTO casilla) {
        this.casilla = casilla;
    }

    public JugadorDTO getJugador() {
        return jugador;
    }

    public void setJugador(JugadorDTO jugador) {
        this.jugador = jugador;
    }
}
