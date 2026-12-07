package dtos;

import com.mycompany.loteria_comun.enums.TipoMensaje;

/**
 * Notificación de arranque de la partida.
 */
public class PartidaArrancadaDTO extends MensajeDTO {

    private static final long serialVersionUID = 1L;

    public PartidaArrancadaDTO() {
    }

    public PartidaArrancadaDTO(TipoMensaje tipoMensaje, String detalleMensaje) {
        super(tipoMensaje, detalleMensaje);
    }
}
