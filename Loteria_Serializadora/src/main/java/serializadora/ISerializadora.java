package serializadora;

import dtos.DominioDTO;
import dtos.MensajeDTO;

/**
 * Contrato para convertir mensajes y snapshots del dominio a arreglos de bytes y viceversa.
 */
public interface ISerializadora {

    /**
     * Serializa un mensaje de protocolo hacia bytes UTF-8.
     */
    byte[] serializar(MensajeDTO mensaje);

    /**
     * Deserializa un arreglo de bytes UTF-8 hacia un {@link MensajeDTO}.
     */
    MensajeDTO deserializar(byte[] mensaje);

    /**
     * Envuelve un {@link DominioDTO} dentro de un mensaje de tipo {@code ESTADO} y lo serializa.
     */
    default byte[] serializar(DominioDTO dominio) {
        if (dominio == null) {
            throw new SerializacionException("El snapshot de dominio a serializar no puede ser nulo.");
        }
        return serializar(MensajeDTO.estado(dominio));
    }
}
