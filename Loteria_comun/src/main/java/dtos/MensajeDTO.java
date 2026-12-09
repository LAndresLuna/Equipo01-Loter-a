package dtos;

import com.mycompany.loteria_comun.enums.TipoMensaje;

/**
 * Base común para los eventos y mensajes intercambiados entre cliente y servidor.
 *
 * @author Andres
 */
public class MensajeDTO implements IEvento {

    private static final long serialVersionUID = 1L;

    private TipoMensaje tipoMensaje;
    private String detalleMensaje;
    private Long idEmisor;

    public MensajeDTO() {
    }

    public MensajeDTO(TipoMensaje tipoMensaje) {
        this.tipoMensaje = tipoMensaje;
    }

    public MensajeDTO(TipoMensaje tipoMensaje, String detalleMensaje) {
        this.tipoMensaje = tipoMensaje;
        this.detalleMensaje = detalleMensaje;
    }

    public MensajeDTO(TipoMensaje tipoMensaje, String detalleMensaje, Long idEmisor) {
        this.tipoMensaje = tipoMensaje;
        this.detalleMensaje = detalleMensaje;
        this.idEmisor = idEmisor;
    }

    @Override
    public TipoMensaje getTipoMensaje() {
        return tipoMensaje;
    }

    public void setTipoMensaje(TipoMensaje tipoMensaje) {
        this.tipoMensaje = tipoMensaje;
    }

    public TipoMensaje getTipo() {
        return tipoMensaje;
    }

    @Override
    public String getDetalleMensaje() {
        return detalleMensaje;
    }

    public void setDetalleMensaje(String detalleMensaje) {
        this.detalleMensaje = detalleMensaje;
    }

    public Long getIdEmisor() {
        return idEmisor;
    }

    public void setIdEmisor(Long idEmisor) {
        this.idEmisor = idEmisor;
    }
}
