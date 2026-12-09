package serializadora;

import com.mycompany.loteria_comun.enums.EstadoPartida;
import com.mycompany.loteria_comun.enums.NombreAccion;
import com.mycompany.loteria_comun.enums.NombreTarjeta;
import com.mycompany.loteria_comun.enums.TipoMensaje;
import dtos.CartaDTO;
import dtos.CartaSeleccionadaDTO;
import dtos.CasillaDTO;
import dtos.DetalleJugadorDTO;
import dtos.DominioDTO;
import dtos.EstadoActualizadoDTO;
import dtos.IEvento;
import dtos.JugadorDTO;
import dtos.JugadorRegistradoDTO;
import dtos.MarcarCasillaDTO;
import dtos.MensajeDTO;
import dtos.PartidaArrancadaDTO;
import dtos.PartidaDTO;
import dtos.ReclamarAccionDTO;
import dtos.RegistrarJugadorDTO;
import dtos.SeleccionarCartaDTO;
import dtos.SolicitudIngresoDTO;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SerializadoraTest {

    private ISerializadora serializadora;

    @BeforeEach
    void setUp() {
        serializadora = SerializadoraFactory.crearSerializadora();
    }

    @Test
    void factoryCreaInstanciaYOcultaImplementacion() {
        assertNotNull(serializadora);
        assertFalse(Modifier.isPublic(Serializadora.class.getModifiers()));
        assertFalse(Modifier.isPublic(serializadora.getClass().getModifiers()));
    }

    @Test
    void roundTripRegistrarJugador() {
        JugadorDTO jugador = crearJugador(1L, "Andrés", "avatar1.png");
        RegistrarJugadorDTO original = new RegistrarJugadorDTO(jugador, "192.168.1.25", 5000);

        MensajeDTO deserializado = serializadora.deserializar(serializadora.serializar(original));
        RegistrarJugadorDTO resultado = assertInstanceOf(RegistrarJugadorDTO.class, deserializado);

        assertEquals(TipoMensaje.REGISTRAR_JUGADOR, resultado.getTipoMensaje());
        assertNotNull(resultado.getJugador());
        assertEquals(1L, resultado.getJugador().getId());
        assertEquals("Andrés", resultado.getJugador().getNombre());
        assertEquals("avatar1.png", resultado.getJugador().getImagen());
        assertEquals("192.168.1.25", resultado.getIp());
        assertEquals(5000, resultado.getPuerto());
    }

    @Test
    void roundTripMarcarCasilla() {
        CasillaDTO casilla = crearCasilla(33L, NombreTarjeta.LA_ARANA, false, 2, 1);
        MarcarCasillaDTO original = new MarcarCasillaDTO(casilla);

        MensajeDTO deserializado = serializadora.deserializar(serializadora.serializar(original));
        MarcarCasillaDTO resultado = assertInstanceOf(MarcarCasillaDTO.class, deserializado);

        assertEquals(TipoMensaje.MARCAR_CASILLA, resultado.getTipoMensaje());
        assertNull(resultado.getJugador());
        assertNotNull(resultado.getCasilla());
        assertEquals(33L, resultado.getCasilla().getId());
        assertEquals(33, resultado.getCasilla().getNumero());
        assertEquals(NombreTarjeta.LA_ARANA, resultado.getCasilla().getNombre());
        assertEquals("img/tarjetas/33.png", resultado.getCasilla().getImagen());
        assertFalse(resultado.getCasilla().isMarcada());
        assertEquals(2, resultado.getCasilla().getFila());
        assertEquals(1, resultado.getCasilla().getColumna());
    }

    @Test
    void roundTripReclamarAccion() {
        ReclamarAccionDTO original = new ReclamarAccionDTO(NombreAccion.CUATRO_ESQUINAS);

        MensajeDTO deserializado = serializadora.deserializar(serializadora.serializar(original));
        ReclamarAccionDTO resultado = assertInstanceOf(ReclamarAccionDTO.class, deserializado);

        assertEquals(TipoMensaje.RECLAMAR_ACCION, resultado.getTipoMensaje());
        assertNull(resultado.getJugador());
        assertEquals(NombreAccion.CUATRO_ESQUINAS, resultado.getAccion());
    }

    @Test
    void roundTripJugadorRegistradoConCartaDe16Casillas() {
        List<CasillaDTO> casillas = new ArrayList<>();
        NombreTarjeta[] tarjetas = NombreTarjeta.values();
        for (int i = 0; i < 16; i++) {
            NombreTarjeta nt = tarjetas[i];
            casillas.add(crearCasilla((long) nt.getNumero(), nt, i == 0, i / 4, i % 4));
        }

        CartaDTO carta = new CartaDTO(10, "img/tableros/10.png", casillas);
        DetalleJugadorDTO detalle = new DetalleJugadorDTO(0, carta);
        JugadorDTO jugador = crearJugador(4L, "Sofía", "avatar4.png");
        jugador.setActivo(true);
        jugador.setDetalle(detalle);

        DominioDTO dominio = new DominioDTO();
        JugadorRegistradoDTO original = new JugadorRegistradoDTO(jugador, dominio);

        MensajeDTO deserializado = serializadora.deserializar(serializadora.serializar(original));
        JugadorRegistradoDTO resultado = assertInstanceOf(JugadorRegistradoDTO.class, deserializado);

        assertEquals(TipoMensaje.JUGADOR_REGISTRADO, resultado.getTipoMensaje());
        assertNotNull(resultado.getDominio());
        CartaDTO cartaResultado = resultado.getJugador().getDetalle().getCarta();
        assertEquals(10, cartaResultado.getNumeroTablero());
        assertEquals("img/tableros/10.png", cartaResultado.getImgTablero());
        assertNotNull(cartaResultado.getCasillas());
        assertEquals(16, cartaResultado.getCasillas().size());
        assertEquals(NombreTarjeta.EL_GALLO, cartaResultado.getCasillas().get(0).getNombre());
        assertTrue(cartaResultado.getCasillas().get(0).isMarcada());
        assertEquals(NombreTarjeta.LA_BANDERA, cartaResultado.getCasillas().get(15).getNombre());
    }

    @Test
    void roundTripEstadoConGrafosAnidadosYCaracteresUtf8() {
        JugadorDTO ganador = crearJugador(7L, "Íñigo Castañeda", "avatar7.png");
        ganador.setActivo(true);
        ganador.setGanador(true);
        ganador.setDetalle(new DetalleJugadorDTO(1300, new CartaDTO(4, "img/tableros/04.png", List.of(
                crearCasilla(33L, NombreTarjeta.LA_ARANA, true, 0, 0),
                crearCasilla(27L, NombreTarjeta.EL_CORAZON, true, 0, 1)
        ))));

        DominioDTO dominio = new DominioDTO();
        dominio.setGanador(ganador);
        dominio.setEstado(EstadoPartida.TERMINADA);
        dominio.setPartidaTerminada(true);

        EstadoActualizadoDTO original = new EstadoActualizadoDTO(
                dominio,
                "¡Lotería! Ganó con La araña y El corazón"
        );

        byte[] bytes = serializadora.serializar(original);
        String json = new String(bytes, StandardCharsets.UTF_8);
        assertTrue(json.contains("Íñigo Castañeda"));
        assertTrue(json.contains("¡Lotería! Ganó con La araña y El corazón"));

        EstadoActualizadoDTO resultado = assertInstanceOf(
                EstadoActualizadoDTO.class, serializadora.deserializar(bytes));

        assertEquals(TipoMensaje.ESTADO, resultado.getTipoMensaje());
        assertNotNull(resultado.getDominio());
        assertEquals("¡Lotería! Ganó con La araña y El corazón", resultado.getDetalleMensaje());
        assertNotNull(resultado.getDominio().getGanador());
        JugadorDTO ganadorLeido = resultado.getDominio().getGanador();
        assertEquals("Íñigo Castañeda", ganadorLeido.getNombre());
        assertTrue(ganadorLeido.isGanador());
        assertEquals(1300, ganadorLeido.getDetalle().getPuntaje());
        assertEquals(2, ganadorLeido.getDetalle().getCarta().getCasillas().size());
        assertEquals(NombreTarjeta.LA_ARANA.getEtiqueta(),
                ganadorLeido.getDetalle().getCarta().getCasillas().get(0).getNombre().getEtiqueta());
        assertEquals(NombreTarjeta.EL_CORAZON,
                ganadorLeido.getDetalle().getCarta().getCasillas().get(1).getNombre());
    }

    @Test
    void sobrecargaSerializarDominioYDeserializacionSinTipoEvento() {
        byte[] bytes = serializadora.serializar(new DominioDTO());
        EstadoActualizadoDTO resultado = assertInstanceOf(
                EstadoActualizadoDTO.class, serializadora.deserializar(bytes));

        assertEquals(TipoMensaje.ESTADO, resultado.getTipoMensaje());
        assertNotNull(resultado.getDominio());

        IEvento evento = new ReclamarAccionDTO(NombreAccion.CENTRO);
        ReclamarAccionDTO reclamar = assertInstanceOf(
                ReclamarAccionDTO.class, serializadora.deserializar(serializadora.serializar(evento)));
        assertEquals(NombreAccion.CENTRO, reclamar.getAccion());

        String jsonSinDiscriminador = "{\"tipoMensaje\":\"MARCAR_CASILLA\",\"casilla\":{\"numero\":5}}";
        MarcarCasillaDTO desdeJsonBase = assertInstanceOf(
                MarcarCasillaDTO.class,
                serializadora.deserializar(jsonSinDiscriminador.getBytes(StandardCharsets.UTF_8)));
        assertEquals(5, desdeJsonBase.getCasilla().getNumero());
    }

    @Test
    void erroresAlSerializarODeserializarLanzanSerializacionException() {
        assertThrows(SerializacionException.class, () -> serializadora.serializar((MensajeDTO) null));
        assertThrows(SerializacionException.class, () -> serializadora.serializar((IEvento) null));
        assertThrows(SerializacionException.class, () -> serializadora.serializar((DominioDTO) null));
        assertThrows(SerializacionException.class, () -> serializadora.serializar(new MensajeDTO()));
        assertThrows(SerializacionException.class, () -> serializadora.deserializar(null));
        assertThrows(SerializacionException.class, () -> serializadora.deserializar(new byte[0]));
        assertThrows(SerializacionException.class,
                () -> serializadora.deserializar("{json-corrupto".getBytes(StandardCharsets.UTF_8)));
        assertThrows(SerializacionException.class,
                () -> serializadora.deserializar("{}".getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void deserializadoraParcialExtraeJugadorYSerializaNuevosDtos() {
        IDeserializadoraParcial parcial = SerializadoraFactory.crearDeserializadoraParcial();
        JugadorDTO jugador = crearJugador(99L, "Sofía", "avatar99.png");
        byte[] bytes = serializadora.serializar(new MarcarCasillaDTO(
                crearCasilla(5L, NombreTarjeta.EL_GALLO, false, 0, 0), jugador));

        Long extraido = parcial.extraerJugador(bytes);
        assertEquals(99L, extraido);

        CartaDTO carta = new CartaDTO(10L, 10, "img/tableros/10.png", List.of());
        SeleccionarCartaDTO sel = new SeleccionarCartaDTO(TipoMensaje.REGISTRAR_JUGADOR, "carta", carta, jugador);
        SeleccionarCartaDTO selLeido = assertInstanceOf(
                SeleccionarCartaDTO.class, serializadora.deserializar(serializadora.serializar(sel)));
        assertEquals("Sofía", selLeido.getJugador().getNombre());
        assertEquals(10L, selLeido.getCarta().getId());

        CartaSeleccionadaDTO seleccionada = new CartaSeleccionadaDTO(TipoMensaje.JUGADOR_REGISTRADO, "ok", carta, 99L);
        CartaSeleccionadaDTO seleccionadaLeida = assertInstanceOf(
                CartaSeleccionadaDTO.class, serializadora.deserializar(serializadora.serializar(seleccionada)));
        assertEquals(99L, seleccionadaLeida.getIdJugador());

        PartidaArrancadaDTO arrancada = new PartidaArrancadaDTO(TipoMensaje.ESTADO, "inicio");
        PartidaArrancadaDTO arrancadaLeida = assertInstanceOf(
                PartidaArrancadaDTO.class, serializadora.deserializar(serializadora.serializar(arrancada)));
        assertEquals("inicio", arrancadaLeida.getDetalleMensaje());

        DominioDTO dominio = new DominioDTO();
        dominio.setEstado(EstadoPartida.SELECCIONANDO_CARTAS);
        dominio.setGanador(jugador);
        EstadoActualizadoDTO estadoLeido = assertInstanceOf(
                EstadoActualizadoDTO.class, serializadora.deserializar(serializadora.serializar(dominio)));
        assertEquals(EstadoPartida.SELECCIONANDO_CARTAS, estadoLeido.getDominio().getEstado());
        assertEquals("Sofía", estadoLeido.getDominio().getGanador().getNombre());
    }

    @Test
    void roundTripSolicitudIngresoYPartidaDtoConUtf8() {
        JugadorDTO anfitrion = crearJugador(101L, "Ash Lynx", "avatar_1.png");
        anfitrion.setActivo(true);
        JugadorDTO solicitante = new JugadorDTO(202L, "Eji Ñoño", "avatar_2.png", false);

        SolicitudIngresoDTO original = new SolicitudIngresoDTO(
                TipoMensaje.SOLICITAR_UNIRSE,
                "Solicitud de Ñoño para unirse",
                202L,
                solicitante,
                List.of(anfitrion),
                "127.0.0.1",
                7002
        );

        byte[] bytes = serializadora.serializar(original);
        String json = new String(bytes, StandardCharsets.UTF_8);
        assertTrue(json.contains("Eji Ñoño"));
        assertTrue(json.contains("Solicitud de Ñoño para unirse"));

        SolicitudIngresoDTO leido = assertInstanceOf(
                SolicitudIngresoDTO.class, serializadora.deserializar(bytes));
        assertEquals(TipoMensaje.SOLICITAR_UNIRSE, leido.getTipoMensaje());
        assertEquals("Solicitud de Ñoño para unirse", leido.getDetalleMensaje());
        assertEquals(202L, leido.getIdEmisor());
        assertNotNull(leido.getSolicitante());
        assertEquals(202L, leido.getSolicitante().getId());
        assertEquals("Eji Ñoño", leido.getSolicitante().getNombre());
        assertFalse(leido.getSolicitante().isActivo());
        assertEquals(1, leido.getJugadoresEnSala().size());
        assertEquals(101L, leido.getJugadoresEnSala().get(0).getId());
        assertTrue(leido.getJugadoresEnSala().get(0).isActivo());
        assertEquals("127.0.0.1", leido.getIp());
        assertEquals(7002, leido.getPuerto());

        for (TipoMensaje tipoCu2 : List.of(
                TipoMensaje.SOLICITAR_UNIRSE,
                TipoMensaje.APROBAR_INGRESO,
                TipoMensaje.RECHAZAR_INGRESO,
                TipoMensaje.NO_DISPONIBLE,
                TipoMensaje.SOLICITUD_RECHAZADA,
                TipoMensaje.SALA_ACTUALIZADA)) {
            String jsonSinDiscriminador = "{\"tipoMensaje\":\"" + tipoCu2.name() + "\",\"puerto\":7005}";
            SolicitudIngresoDTO sinDisc = assertInstanceOf(
                    SolicitudIngresoDTO.class,
                    serializadora.deserializar(jsonSinDiscriminador.getBytes(StandardCharsets.UTF_8)));
            assertEquals(tipoCu2, sinDisc.getTipoMensaje());
            assertEquals(7005, sinDisc.getPuerto());
        }

        PartidaDTO partidaDto = new PartidaDTO(
                List.of(),
                List.of(anfitrion),
                null,
                List.of(solicitante),
                anfitrion
        );
        DominioDTO dominio = new DominioDTO();
        dominio.setPartida(partidaDto);
        EstadoActualizadoDTO estadoLeido = assertInstanceOf(
                EstadoActualizadoDTO.class,
                serializadora.deserializar(serializadora.serializar(dominio)));
        PartidaDTO partidaLeida = estadoLeido.getDominio().getPartida();
        assertNotNull(partidaLeida.getAnfitrion());
        assertEquals(101L, partidaLeida.getAnfitrion().getId());
        assertEquals(1, partidaLeida.getSolicitudesPendientes().size());
        assertEquals(202L, partidaLeida.getSolicitudesPendientes().get(0).getId());
    }

    @Test
    void deserializadoraParcialExtraeTipoYDistinguirEmisorDeSolicitante() {
        IDeserializadoraParcial parcial = SerializadoraFactory.crearDeserializadoraParcial();

        JugadorDTO anfitrion = new JugadorDTO(101L, "Anfitrión", "avatar_1.png", true);
        JugadorDTO candidato = new JugadorDTO(202L, "Solicitante", "avatar_2.png", false);

        byte[] solicitudBytes = serializadora.serializar(new SolicitudIngresoDTO(
                TipoMensaje.SOLICITAR_UNIRSE,
                candidato,
                "127.0.0.1",
                7002
        ));
        assertEquals(TipoMensaje.SOLICITAR_UNIRSE, parcial.extraerTipo(solicitudBytes));
        assertEquals(202L, parcial.extraerJugador(solicitudBytes));

        SolicitudIngresoDTO aprobacion = new SolicitudIngresoDTO(
                TipoMensaje.APROBAR_INGRESO,
                null,
                101L,
                candidato,
                List.of(anfitrion),
                "127.0.0.1",
                7001
        );
        byte[] aprobacionBytes = serializadora.serializar(aprobacion);
        assertEquals(TipoMensaje.APROBAR_INGRESO, parcial.extraerTipo(aprobacionBytes));
        assertEquals(101L, parcial.extraerJugador(aprobacionBytes));
        SolicitudIngresoDTO aprobacionLeida = assertInstanceOf(
                SolicitudIngresoDTO.class, serializadora.deserializar(aprobacionBytes));
        assertEquals(202L, aprobacionLeida.getSolicitante().getId());

        SolicitudIngresoDTO rechazo = new SolicitudIngresoDTO(
                TipoMensaje.RECHAZAR_INGRESO,
                "Rechazado por anfitrión",
                101L,
                candidato,
                List.of(anfitrion),
                "127.0.0.1",
                7001
        );
        byte[] rechazoBytes = serializadora.serializar(rechazo);
        assertEquals(TipoMensaje.RECHAZAR_INGRESO, parcial.extraerTipo(rechazoBytes));
        assertEquals(101L, parcial.extraerJugador(rechazoBytes));

        SolicitudIngresoDTO aprobacionSinEmisorNiSala = new SolicitudIngresoDTO(
                TipoMensaje.APROBAR_INGRESO,
                candidato,
                List.of(),
                "127.0.0.1",
                7001
        );
        assertNull(parcial.extraerJugador(serializadora.serializar(aprobacionSinEmisorNiSala)));

        SolicitudIngresoDTO aprobacionFallbackSala = new SolicitudIngresoDTO(
                TipoMensaje.APROBAR_INGRESO,
                candidato,
                List.of(anfitrion),
                "127.0.0.1",
                7001
        );
        assertEquals(101L, parcial.extraerJugador(serializadora.serializar(aprobacionFallbackSala)));

        assertNull(parcial.extraerJugador(serializadora.serializar(new DominioDTO())));
        assertEquals(TipoMensaje.ESTADO, parcial.extraerTipo(serializadora.serializar(new DominioDTO())));

        assertThrows(SerializacionException.class, () -> parcial.extraerTipo(null));
        assertThrows(SerializacionException.class, () -> parcial.extraerTipo(new byte[0]));
        assertThrows(SerializacionException.class,
                () -> parcial.extraerTipo("{\"tipoMensaje\":\"NO_EXISTE\"}".getBytes(StandardCharsets.UTF_8)));
        assertThrows(SerializacionException.class,
                () -> parcial.extraerJugador("{corrupto".getBytes(StandardCharsets.UTF_8)));
    }

    private static JugadorDTO crearJugador(Long id, String nombre, String imagen) {
        return new JugadorDTO(id, nombre, imagen);
    }

    private static CasillaDTO crearCasilla(Long id, NombreTarjeta tarjeta, boolean marcada, int fila, int columna) {
        CasillaDTO casilla = new CasillaDTO();
        casilla.setId(id);
        casilla.setNumero(tarjeta.getNumero());
        casilla.setNombre(tarjeta);
        casilla.setImagen(String.format("img/tarjetas/%02d.png", tarjeta.getNumero()));
        casilla.setMarcada(marcada);
        casilla.setFila(fila);
        casilla.setColumna(columna);
        return casilla;
    }
}
