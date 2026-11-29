package serializadora;

import com.mycompany.loteria_comun.enums.NombreAccion;
import com.mycompany.loteria_comun.enums.NombreTarjeta;
import com.mycompany.loteria_comun.enums.TipoMensaje;
import dtos.CartaDTO;
import dtos.CasillaDTO;
import dtos.DetalleJugadorDTO;
import dtos.DominioDTO;
import dtos.JugadorDTO;
import dtos.MensajeDTO;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SerializadoraTest {

    private ISerializadora serializadora;

    @BeforeEach
    void setUp() {
        serializadora = SerializadoraFactory.crear();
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
        MensajeDTO original = MensajeDTO.registrarJugador(jugador, "192.168.1.25", 5000);

        MensajeDTO resultado = serializadora.deserializar(serializadora.serializar(original));

        assertEquals(TipoMensaje.REGISTRAR_JUGADOR, resultado.getTipo());
        assertNotNull(resultado.getJugador());
        assertEquals(1L, resultado.getJugador().getId());
        assertEquals("Andrés", resultado.getJugador().getNombre());
        assertEquals("avatar1.png", resultado.getJugador().getImagen());
        assertEquals("192.168.1.25", resultado.getIp());
        assertEquals(5000, resultado.getPuerto());
    }

    @Test
    void roundTripMarcarCasilla() {
        JugadorDTO jugador = crearJugador(2L, "María", "avatar2.png");
        CasillaDTO casilla = crearCasilla(33L, NombreTarjeta.LA_ARANA, false, 2, 1);
        MensajeDTO original = MensajeDTO.marcarCasilla(jugador, casilla);

        MensajeDTO resultado = serializadora.deserializar(serializadora.serializar(original));

        assertEquals(TipoMensaje.MARCAR_CASILLA, resultado.getTipo());
        assertEquals(2L, resultado.getJugador().getId());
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
        JugadorDTO jugador = crearJugador(3L, "Peña", "avatar3.png");
        MensajeDTO original = MensajeDTO.reclamarAccion(jugador, NombreAccion.CUATRO_ESQUINAS);

        MensajeDTO resultado = serializadora.deserializar(serializadora.serializar(original));

        assertEquals(TipoMensaje.RECLAMAR_ACCION, resultado.getTipo());
        assertEquals(3L, resultado.getJugador().getId());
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
        MensajeDTO original = MensajeDTO.jugadorRegistrado(jugador, dominio);

        MensajeDTO resultado = serializadora.deserializar(serializadora.serializar(original));

        assertEquals(TipoMensaje.JUGADOR_REGISTRADO, resultado.getTipo());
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

        MensajeDTO original = new MensajeDTO(
                TipoMensaje.ESTADO,
                ganador,
                null,
                NombreAccion.LLENA,
                new DominioDTO(),
                null,
                null,
                "¡Lotería! Ganó con La araña y El corazón"
        );

        byte[] bytes = serializadora.serializar(original);
        String json = new String(bytes, StandardCharsets.UTF_8);
        assertTrue(json.contains("Íñigo Castañeda"));
        assertTrue(json.contains("¡Lotería! Ganó con La araña y El corazón"));

        MensajeDTO resultado = serializadora.deserializar(bytes);

        assertEquals(TipoMensaje.ESTADO, resultado.getTipo());
        assertNotNull(resultado.getDominio());
        assertEquals("¡Lotería! Ganó con La araña y El corazón", resultado.getDetalleMensaje());
        assertEquals(NombreAccion.LLENA, resultado.getAccion());
        assertNotNull(resultado.getJugador());
        assertEquals("Íñigo Castañeda", resultado.getJugador().getNombre());
        assertTrue(resultado.getJugador().isGanador());
        assertEquals(1300, resultado.getJugador().getDetalle().getPuntaje());
        assertEquals(2, resultado.getJugador().getDetalle().getCarta().getCasillas().size());
        assertEquals(NombreTarjeta.LA_ARANA.getEtiqueta(),
                resultado.getJugador().getDetalle().getCarta().getCasillas().get(0).getNombre().getEtiqueta());
        assertEquals(NombreTarjeta.EL_CORAZON,
                resultado.getJugador().getDetalle().getCarta().getCasillas().get(1).getNombre());
    }

    @Test
    void sobrecargaSerializarDominioEnvuelveEnEstado() {
        byte[] bytes = serializadora.serializar(new DominioDTO());
        MensajeDTO resultado = serializadora.deserializar(bytes);

        assertEquals(TipoMensaje.ESTADO, resultado.getTipo());
        assertNotNull(resultado.getDominio());
    }

    @Test
    void erroresAlSerializarODeserializarLanzanSerializacionException() {
        assertThrows(SerializacionException.class, () -> serializadora.serializar((MensajeDTO) null));
        assertThrows(SerializacionException.class, () -> serializadora.serializar((DominioDTO) null));
        assertThrows(SerializacionException.class, () -> serializadora.serializar(new MensajeDTO()));
        assertThrows(SerializacionException.class, () -> serializadora.deserializar(null));
        assertThrows(SerializacionException.class, () -> serializadora.deserializar(new byte[0]));
        assertThrows(SerializacionException.class,
                () -> serializadora.deserializar("{json-corrupto".getBytes(StandardCharsets.UTF_8)));
        assertThrows(SerializacionException.class,
                () -> serializadora.deserializar("{}".getBytes(StandardCharsets.UTF_8)));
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
