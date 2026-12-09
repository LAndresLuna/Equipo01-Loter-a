package serializadora;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.mycompany.loteria_comun.enums.TipoMensaje;
import dtos.CartaSeleccionadaDTO;
import dtos.EstadoActualizadoDTO;
import dtos.JugadorRegistradoDTO;
import dtos.MarcarCasillaDTO;
import dtos.MensajeDTO;
import dtos.PartidaArrancadaDTO;
import dtos.ReclamarAccionDTO;
import dtos.RegistrarJugadorDTO;
import dtos.SeleccionarCartaDTO;
import dtos.SolicitudIngresoDTO;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Implementación JSON (UTF-8) de {@link ISerializadora} usando Gson con deserialización polimórfica de eventos.
 */
class Serializadora implements ISerializadora, IDeserializadoraParcial {

    private static final String CAMPO_TIPO_EVENTO = "tipoEvento";

    private static final Map<TipoMensaje, Class<? extends MensajeDTO>> CLASES_POR_TIPO = Map.ofEntries(
            Map.entry(TipoMensaje.REGISTRAR_JUGADOR, RegistrarJugadorDTO.class),
            Map.entry(TipoMensaje.MARCAR_CASILLA, MarcarCasillaDTO.class),
            Map.entry(TipoMensaje.RECLAMAR_ACCION, ReclamarAccionDTO.class),
            Map.entry(TipoMensaje.JUGADOR_REGISTRADO, JugadorRegistradoDTO.class),
            Map.entry(TipoMensaje.ESTADO, EstadoActualizadoDTO.class),
            Map.entry(TipoMensaje.SOLICITAR_UNIRSE, SolicitudIngresoDTO.class),
            Map.entry(TipoMensaje.APROBAR_INGRESO, SolicitudIngresoDTO.class),
            Map.entry(TipoMensaje.RECHAZAR_INGRESO, SolicitudIngresoDTO.class),
            Map.entry(TipoMensaje.NO_DISPONIBLE, SolicitudIngresoDTO.class),
            Map.entry(TipoMensaje.SOLICITUD_RECHAZADA, SolicitudIngresoDTO.class),
            Map.entry(TipoMensaje.SALA_ACTUALIZADA, SolicitudIngresoDTO.class)
    );

    private static final Map<String, Class<? extends MensajeDTO>> CLASES_POR_NOMBRE = Map.ofEntries(
            Map.entry(RegistrarJugadorDTO.class.getSimpleName(), RegistrarJugadorDTO.class),
            Map.entry(MarcarCasillaDTO.class.getSimpleName(), MarcarCasillaDTO.class),
            Map.entry(ReclamarAccionDTO.class.getSimpleName(), ReclamarAccionDTO.class),
            Map.entry(JugadorRegistradoDTO.class.getSimpleName(), JugadorRegistradoDTO.class),
            Map.entry(EstadoActualizadoDTO.class.getSimpleName(), EstadoActualizadoDTO.class),
            Map.entry(SeleccionarCartaDTO.class.getSimpleName(), SeleccionarCartaDTO.class),
            Map.entry(CartaSeleccionadaDTO.class.getSimpleName(), CartaSeleccionadaDTO.class),
            Map.entry(PartidaArrancadaDTO.class.getSimpleName(), PartidaArrancadaDTO.class),
            Map.entry(SolicitudIngresoDTO.class.getSimpleName(), SolicitudIngresoDTO.class),
            Map.entry(MensajeDTO.class.getSimpleName(), MensajeDTO.class)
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
        JsonObject objeto = parsearObjeto(datos);
        TipoMensaje tipo = leerTipo(objeto);
        Class<? extends MensajeDTO> claseDestino = resolverClase(objeto, tipo);
        try {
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
    public TipoMensaje extraerTipo(byte[] mensaje) {
        return leerTipo(parsearObjeto(mensaje));
    }

    @Override
    public Long extraerJugador(byte[] mensaje) {
        JsonObject objeto = parsearObjeto(mensaje);
        TipoMensaje tipo = leerTipo(objeto);

        Long idEmisor = extraerLong(objeto.get("idEmisor"));
        if (idEmisor != null) {
            return idEmisor;
        }
        Long idDesdeJugador = extraerIdDeObjeto(objeto, "jugador");
        if (idDesdeJugador != null) {
            return idDesdeJugador;
        }
        Long idJugador = extraerLong(objeto.get("idJugador"));
        if (idJugador != null) {
            return idJugador;
        }
        if (tipo == TipoMensaje.APROBAR_INGRESO || tipo == TipoMensaje.RECHAZAR_INGRESO) {
            // En aprobación/rechazo, "solicitante" es el candidato evaluado, no el anfitrión emisor.
            return extraerIdPrimerElementoLista(objeto, "jugadoresEnSala");
        }
        return extraerIdDeObjeto(objeto, "solicitante");
    }

    private JsonObject parsearObjeto(byte[] datos) {
        if (datos == null || datos.length == 0) {
            throw new SerializacionException("Los bytes a deserializar no pueden ser nulos ni vacíos.");
        }
        String json = new String(datos, StandardCharsets.UTF_8);
        try {
            JsonElement elemento = JsonParser.parseString(json);
            if (elemento == null || !elemento.isJsonObject()) {
                throw new SerializacionException("El mensaje deserializado no contiene un TipoMensaje válido.");
            }
            return elemento.getAsJsonObject();
        } catch (JsonParseException | IllegalStateException ex) {
            throw new SerializacionException("Error al deserializar el JSON del mensaje.", ex);
        }
    }

    private TipoMensaje leerTipo(JsonObject objeto) {
        JsonElement tipoEl = objeto.get("tipoMensaje");
        if (tipoEl == null || !tipoEl.isJsonPrimitive()) {
            throw new SerializacionException("El mensaje deserializado no contiene un TipoMensaje válido.");
        }
        try {
            return TipoMensaje.valueOf(tipoEl.getAsString());
        } catch (IllegalArgumentException ex) {
            throw new SerializacionException("El mensaje deserializado no contiene un TipoMensaje válido.", ex);
        }
    }

    private static Long extraerIdDeObjeto(JsonObject objeto, String campo) {
        if (objeto == null || !objeto.has(campo)) {
            return null;
        }
        JsonElement elem = objeto.get(campo);
        if (elem == null || !elem.isJsonObject()) {
            return null;
        }
        return extraerLong(elem.getAsJsonObject().get("id"));
    }

    private static Long extraerIdPrimerElementoLista(JsonObject objeto, String campoLista) {
        if (objeto == null || !objeto.has(campoLista)) {
            return null;
        }
        JsonElement elem = objeto.get(campoLista);
        if (elem == null || !elem.isJsonArray()) {
            return null;
        }
        JsonArray lista = elem.getAsJsonArray();
        if (lista.isEmpty() || !lista.get(0).isJsonObject()) {
            return null;
        }
        return extraerLong(lista.get(0).getAsJsonObject().get("id"));
    }

    private static Long extraerLong(JsonElement elemento) {
        if (elemento == null || !elemento.isJsonPrimitive()) {
            return null;
        }
        JsonPrimitive prim = elemento.getAsJsonPrimitive();
        if (prim.isNumber()) {
            return prim.getAsLong();
        }
        if (prim.isString()) {
            try {
                return Long.parseLong(prim.getAsString().trim());
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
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
