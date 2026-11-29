package serializadora;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import dtos.MensajeDTO;

import java.nio.charset.StandardCharsets;

/**
 * Implementación JSON (UTF-8) de {@link ISerializadora} usando  Gson.
 */
class Serializadora implements ISerializadora {

    private final Gson gson = new GsonBuilder().create();

    @Override
    public byte[] serializar(MensajeDTO mensaje) {
        if (mensaje == null) {
            throw new SerializacionException("El mensaje a serializar no puede ser nulo.");
        }
        if (mensaje.getTipo() == null) {
            throw new SerializacionException("El mensaje debe especificar un TipoMensaje.");
        }
        return gson.toJson(mensaje).getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public MensajeDTO deserializar(byte[] datos) {
        if (datos == null || datos.length == 0) {
            throw new SerializacionException("Los bytes a deserializar no pueden ser nulos ni vacíos.");
        }
        String json = new String(datos, StandardCharsets.UTF_8);
        final MensajeDTO resultado;
        try {
            resultado = gson.fromJson(json, MensajeDTO.class);
        } catch (JsonParseException ex) {
            throw new SerializacionException("Error al deserializar el JSON del mensaje.", ex);
        }
        if (resultado == null || resultado.getTipo() == null) {
            throw new SerializacionException("El mensaje deserializado no contiene un TipoMensaje válido.");
        }
        return resultado;
    }
}
