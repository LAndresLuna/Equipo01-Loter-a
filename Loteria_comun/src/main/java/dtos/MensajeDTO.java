package dtos;

import com.mycompany.loteria_comun.enums.NombreAccion;
import com.mycompany.loteria_comun.enums.TipoMensaje;
import java.io.Serializable;

/**
 * Mensajes intercambiados entre cliente y servidor.
 * @author Andres
 */
public class MensajeDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private TipoMensaje tipo;
    private JugadorDTO jugador;
    private CasillaDTO casilla;
    private NombreAccion accion;
    private DominioDTO dominio;
    private String ip;
    private Integer puerto;
    private String detalleMensaje;

    public MensajeDTO() {
    }

    public MensajeDTO(
            TipoMensaje tipo,
            JugadorDTO jugador,
            CasillaDTO casilla,
            NombreAccion accion,
            DominioDTO dominio,
            String ip,
            Integer puerto,
            String detalleMensaje) {
        this.tipo = tipo;
        this.jugador = jugador;
        this.casilla = casilla;
        this.accion = accion;
        this.dominio = dominio;
        this.ip = ip;
        this.puerto = puerto;
        this.detalleMensaje = detalleMensaje;
    }

    /**
     * Crea un mensaje para solicitar el registro de un jugador en la partida.
     */
    public static MensajeDTO registrarJugador(JugadorDTO jugador) {
        return registrarJugador(jugador, null, null);
    }

    /**
     * Crea un mensaje para solicitar el registro de un jugador indicando su endpoint de retorno.
     */
    public static MensajeDTO registrarJugador(JugadorDTO jugador, String ip, Integer puerto) {
        return new MensajeDTO(TipoMensaje.REGISTRAR_JUGADOR, jugador, null, null, null, ip, puerto, null);
    }

    /**
     * Crea un mensaje para indicar que un jugador intenta marcar una casilla.
     */
    public static MensajeDTO marcarCasilla(JugadorDTO jugador, CasillaDTO casilla) {
        return new MensajeDTO(TipoMensaje.MARCAR_CASILLA, jugador, casilla, null, null, null, null, null);
    }

    /**
     * Crea un mensaje para reclamar una jugada de puntaje.
     */
    public static MensajeDTO reclamarAccion(JugadorDTO jugador, NombreAccion accion) {
        return new MensajeDTO(TipoMensaje.RECLAMAR_ACCION, jugador, null, accion, null, null, null, null);
    }

    /**
     * Crea un mensaje de confirmación de registro con el estado inicial asignado.
     */
    public static MensajeDTO jugadorRegistrado(JugadorDTO jugador, DominioDTO dominio) {
        return new MensajeDTO(TipoMensaje.JUGADOR_REGISTRADO, jugador, null, null, dominio, null, null, null);
    }

    /**
     * Crea un mensaje de difusión con el estado actual del dominio.
     */
    public static MensajeDTO estado(DominioDTO dominio) {
        return estado(dominio, null);
    }

    /**
     * Crea un mensaje de difusión con el estado actual del dominio y un detalle informativo.
     */
    public static MensajeDTO estado(DominioDTO dominio, String detalleMensaje) {
        return new MensajeDTO(TipoMensaje.ESTADO, null, null, null, dominio, null, null, detalleMensaje);
    }

    public TipoMensaje getTipo() {
        return tipo;
    }

    public JugadorDTO getJugador() {
        return jugador;
    }

    public CasillaDTO getCasilla() {
        return casilla;
    }

    public NombreAccion getAccion() {
        return accion;
    }

    public DominioDTO getDominio() {
        return dominio;
    }

    public String getIp() {
        return ip;
    }

    public Integer getPuerto() {
        return puerto;
    }

    public String getDetalleMensaje() {
        return detalleMensaje;
    }
}
