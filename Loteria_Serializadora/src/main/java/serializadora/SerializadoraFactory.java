package serializadora;

/**
 * Fábrica pública para obtener instancias de {@link ISerializadora} ocultando la implementación.
 */
public final class SerializadoraFactory {

    private SerializadoraFactory() {
    }

    /**
     * Crea una nueva instancia de {@link ISerializadora}.
     */
    public static ISerializadora crearSerializadora() {
        return new Serializadora();
    }
    
    public static IDeserializadoraParcial crearDeserializadoraParcial(){
        return new Serializadora();
    }
}
