package dtos;

import com.mycompany.loteria_comun.enums.TipoMensaje;

/**
 * Evento enviado por un cliente para solicitar su registro en la partida.
 */
public class RegistrarJugadorDTO extends MensajeDTO {

    private static final long serialVersionUID = 1L;

    private JugadorDTO jugador;
    private String ip;
    private Integer puerto;

    public RegistrarJugadorDTO() {
        super(TipoMensaje.REGISTRAR_JUGADOR);
    }

    public RegistrarJugadorDTO(JugadorDTO jugador) {
        this(jugador, null, null, null);
    }

    public RegistrarJugadorDTO(JugadorDTO jugador, String ip, Integer puerto) {
        this(jugador, ip, puerto, null);
    }

    public RegistrarJugadorDTO(JugadorDTO jugador, String ip, Integer puerto, String detalleMensaje) {
        super(TipoMensaje.REGISTRAR_JUGADOR, detalleMensaje);
        this.jugador = jugador;
        this.ip = ip;
        this.puerto = puerto;
    }

    public JugadorDTO getJugador() {
        return jugador;
    }

    public void setJugador(JugadorDTO jugador) {
        this.jugador = jugador;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public Integer getPuerto() {
        return puerto;
    }

    public void setPuerto(Integer puerto) {
        this.puerto = puerto;
    }
}
