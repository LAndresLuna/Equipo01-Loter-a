package serializadora;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mycompany.loteria_comun.enums.TipoMensaje;
import dtos.CartaSeleccionadaDTO;
import dtos.EstadoActualizadoDTO;
import dtos.JugadorDTO;
import dtos.JugadorRegistradoDTO;
import dtos.MarcarCasillaDTO;
import dtos.MensajeDTO;
import dtos.PartidaArrancadaDTO;
import dtos.ReclamarAccionDTO;
import dtos.RegistrarJugadorDTO;
import dtos.SeleccionarCartaDTO;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Implementación JSON (UTF-8) de {@link ISerializadora} usando Gson con deserialización polimórfica de eventos.
 */
class Serializadora implements ISerializadora, IDeserializadoraParcial {

    private static final String CAMPO_TIPO_EVENTO = "tipoEvento";

    private static final Map<TipoMensaje, Class<? extends MensajeDTO>> CLASES_POR_TIPO = Map.of(
            TipoMensaje.REGISTRAR_JUGADOR, RegistrarJugadorDTO.class,
            TipoMensaje.MARCAR_CASILLA, MarcarCasillaDTO.class,
            TipoMensaje.RECLAMAR_ACCION, ReclamarAccionDTO.class,
            TipoMensaje.JUGADOR_REGISTRADO, JugadorRegistradoDTO.class,
            TipoMensaje.ESTADO, EstadoActualizadoDTO.class
    );

    private static final Map<String, Class<? extends MensajeDTO>> CLASES_POR_NOMBRE = Map.of(
            RegistrarJugadorDTO.class.getSimpleName(), RegistrarJugadorDTO.class,
            MarcarCasillaDTO.class.getSimpleName(), MarcarCasillaDTO.class,
            ReclamarAccionDTO.class.getSimpleName(), ReclamarAccionDTO.class,
            JugadorRegistradoDTO.class.getSimpleName(), JugadorRegistradoDTO.class,
            EstadoActualizadoDTO.class.getSimpleName(), EstadoActualizadoDTO.class,
            SeleccionarCartaDTO.class.getSimpleName(), SeleccionarCartaDTO.class,
            CartaSeleccionadaDTO.class.getSimpleName(), CartaSeleccionadaDTO.class,
            PartidaArrancadaDTO.class.getSimpleName(), PartidaArrancadaDTO.class,
            MensajeDTO.class.getSimpleName(), MensajeDTO.class
    );

    private final Gson gson = new GsonBuilder().create();

    @Override
    public byte[] serializar(MensajeDTO mensaje) {
        if (mensaje == null) {
            throw new SerializacionException("El mensaje a serializar no puede ser nulo.");
        }
        if (mensaje.getTipoMensaje() == null) {
            throw new SerializacionException("El mensaje debe especificar un TipoMensaje.");
        }
        JsonObject tree = gson.toJsonTree(mensaje, mensaje.getClass()).getAsJsonObject();
        tree.addProperty(CAMPO_TIPO_EVENTO, mensaje.getClass().getSimpleName());
        return gson.toJson(tree).getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public MensajeDTO deserializar(byte[] datos) {
        if (datos == null || datos.length == 0) {
            throw new SerializacionException("Los bytes a deserializar no pueden ser nulos ni vacíos.");
        }
        String json = new String(datos, StandardCharsets.UTF_8);
        try {
            JsonElement elemento = JsonParser.parseString(json);
            if (elemento == null || !elemento.isJsonObject()) {
                throw new SerializacionException("El mensaje deserializado no contiene un TipoMensaje válido.");
            }
            JsonObject objeto = elemento.getAsJsonObject();
            MensajeDTO cabecera = gson.fromJson(objeto, MensajeDTO.class);
            if (cabecera == null || cabecera.getTipoMensaje() == null) {
                throw new SerializacionException("El mensaje deserializado no contiene un TipoMensaje válido.");
            }
            Class<? extends MensajeDTO> claseDestino = resolverClase(objeto, cabecera.getTipoMensaje());
            MensajeDTO resultado = gson.fromJson(objeto, claseDestino);
            if (resultado == null || resultado.getTipoMensaje() == null) {
                throw new SerializacionException("El mensaje deserializado no contiene un TipoMensaje válido.");
            }
            return resultado;
        } catch (JsonParseException | IllegalStateException ex) {
            throw new SerializacionException("Error al deserializar el JSON del mensaje.", ex);
        }
    }

    @Override
    public JugadorDTO extraerJugador(byte[] mensaje) {
        MensajeDTO evento = deserializar(mensaje);
        JugadorDTO jugador = switch (evento) {
            case RegistrarJugadorDTO r -> r.getJugador();
            case MarcarCasillaDTO m -> m.getJugador();
            case ReclamarAccionDTO r -> r.getJugador();
            case JugadorRegistradoDTO j -> j.getJugador();
            case SeleccionarCartaDTO s -> s.getJugador();
            default -> null;
        };
        if (jugador == null) {
            throw new SerializacionException("El mensaje deserializado no contiene destinatario.");
        }
        return jugador;
    }

    private Class<? extends MensajeDTO> resolverClase(JsonObject objeto, TipoMensaje tipo) {
        if (objeto.has(CAMPO_TIPO_EVENTO) && objeto.get(CAMPO_TIPO_EVENTO).isJsonPrimitive()) {
            Class<? extends MensajeDTO> porNombre = CLASES_POR_NOMBRE.get(objeto.get(CAMPO_TIPO_EVENTO).getAsString());
            if (porNombre != null) {
                return porNombre;
            }
        }
        return CLASES_POR_TIPO.getOrDefault(tipo, MensajeDTO.class);
    }
}
