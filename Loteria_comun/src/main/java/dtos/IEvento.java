package dtos;

import com.mycompany.loteria_comun.enums.TipoMensaje;
import java.io.Serializable;

/**
 * Contrato base para los eventos y mensajes intercambiados entre cliente y servidor.
 */
public interface IEvento extends Serializable {

    TipoMensaje getTipoMensaje();

    String getDetalleMensaje();
}
