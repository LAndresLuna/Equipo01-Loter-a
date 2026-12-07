package com.mycompany.loteria_dominio;

import com.mycompany.loteria_comun.enums.EstadoPartida;
import com.mycompany.loteria_comun.enums.NombreTarjeta;
import dtos.CartaDTO;
import dtos.DominioDTO;
import dtos.JugadorDTO;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoteriaDominioTest {

    @Test
    void casillaMarcarValidaTarjetaYEvitaDobleMarcado() {
        Tarjeta gallo = new Tarjeta(NombreTarjeta.EL_GALLO);
        Tarjeta dama = new Tarjeta(NombreTarjeta.LA_DAMA);
        Casilla casilla = new Casilla(gallo, 0, 0);

        assertFalse(casilla.marcar(dama));
        assertFalse(casilla.isMarcada());

        assertTrue(casilla.marcar(gallo));
        assertTrue(casilla.isMarcada());

        assertFalse(casilla.marcar(gallo));
    }

    @Test
    void partidaSacarTarjetaYMapperPopulanEstadoYIdCarta() {
        Partida partida = new Partida();
        AtomicReference<DominioDTO> ultimoEstado = new AtomicReference<>();
        partida.suscribir(ultimoEstado::set);

        partida.registrarJugador(new JugadorDTO(10L, "Ana", "avatar_1"));
        assertNotNull(ultimoEstado.get());
        assertEquals(EstadoPartida.EN_CURSO, ultimoEstado.get().getEstado());
        CartaDTO carta = ultimoEstado.get().getPartida().getJugadores().get(0).getDetalle().getCarta();
        assertNotNull(carta.getId());

        Tarjeta sacada = partida.sacarTarjeta();
        assertNotNull(sacada);
        assertEquals(sacada.getNumero(), ultimoEstado.get().getTarjetaActual().getNumero());

        for (int i = 0; i < 53; i++) {
            assertNotNull(partida.sacarTarjeta());
        }
        assertNull(partida.sacarTarjeta());
        assertTrue(ultimoEstado.get().isPartidaTerminada());
        assertEquals(EstadoPartida.TERMINADA, ultimoEstado.get().getEstado());
    }
}
