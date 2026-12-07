package dtos;

import com.mycompany.loteria_comun.enums.TipoMensaje;

/**
 * Evento de difusión emitido por el servidor con el snapshot actual del Blackboard.
 */
public class EstadoActualizadoDTO extends MensajeDTO {

    private static final long serialVersionUID = 1L;

    private DominioDTO dominio;

    public EstadoActualizadoDTO() {
        super(TipoMensaje.ESTADO);
    }

    public EstadoActualizadoDTO(DominioDTO dominio) {
        this(dominio, null);
    }

    public EstadoActualizadoDTO(DominioDTO dominio, String detalleMensaje) {
        super(TipoMensaje.ESTADO, detalleMensaje);
        this.dominio = dominio;
    }

    public DominioDTO getDominio() {
        return dominio;
    }

    public void setDominio(DominioDTO dominio) {
        this.dominio = dominio;
    }
}
