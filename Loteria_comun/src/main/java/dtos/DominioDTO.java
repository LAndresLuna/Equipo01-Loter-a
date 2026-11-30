package dtos;

import java.io.Serializable;
import java.util.List;

/**
 * Instantánea del estado compartido del Blackboard (Dominio) enviada a las vistas.
 *
 * @author maria
 */
public class DominioDTO implements Serializable {

    private static final long serialVersionUID = 1L;
    private JugadorDTO ganador;
    private PartidaDTO partida;
    private TarjetaDTO tarjetaActual;
    private String mensajeError;
    private Long idJugadorError;
    private boolean partidaTerminada;

    public DominioDTO() {
    }

    public DominioDTO(PartidaDTO partida, TarjetaDTO tarjetaActual, String mensajeError, boolean partidaTerminada) {
        this.partida = partida;
        this.tarjetaActual = tarjetaActual;
        this.mensajeError = mensajeError;
        this.partidaTerminada = partidaTerminada;
    }

    public PartidaDTO getPartida() {
        return partida;
    }

    public void setPartida(PartidaDTO partida) {
        this.partida = partida;
    }

    public TarjetaDTO getTarjetaActual() {
        return tarjetaActual;
    }

    public void setTarjetaActual(TarjetaDTO tarjetaActual) {
        this.tarjetaActual = tarjetaActual;
    }

    public String getMensajeError() {
        return mensajeError;
    }

    public void setMensajeError(String mensajeError) {
        this.mensajeError = mensajeError;
    }

    public Long getIdJugadorError() {
        return idJugadorError;
    }

    public void setIdJugadorError(Long idJugadorError) {
        this.idJugadorError = idJugadorError;
    }

    public boolean isPartidaTerminada() {
        return partidaTerminada;
    }

    public void setPartidaTerminada(boolean partidaTerminada) {
        this.partidaTerminada = partidaTerminada;
    }
}
