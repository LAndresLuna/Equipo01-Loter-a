package serializadora;

/**
 * Excepción lanzada cuando falla la serialización o deserialización de mensajes.
 */
public class SerializacionException extends RuntimeException {

    public SerializacionException(String message) {
        super(message);
    }

    public SerializacionException(String message, Throwable cause) {
        super(message, cause);
    }
}
