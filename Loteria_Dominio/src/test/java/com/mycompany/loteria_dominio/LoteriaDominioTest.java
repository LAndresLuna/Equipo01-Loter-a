package com.mycompany.loteria_dominio;

import com.mycompany.loteria_comun.enums.EstadoPartida;
import com.mycompany.loteria_comun.enums.NombreTarjeta;
import dtos.CartaDTO;
import dtos.DominioDTO;
import dtos.JugadorDTO;
import dtos.PartidaDTO;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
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

    @Test
    void solicitarUnirseYAprobarIngresoActivaJugadorYNotificaUnaSolaVez() {
        Partida partida = new Partida(4);
        AtomicInteger notificaciones = new AtomicInteger(0);
        AtomicReference<DominioDTO> ultimoEstado = new AtomicReference<>();
        partida.suscribir(dom -> {
            notificaciones.incrementAndGet();
            ultimoEstado.set(dom);
        });

        partida.registrarJugador(new JugadorDTO(1L, "Ash", "avatar_1"));
        assertEquals(1, notificaciones.get());
        assertNotNull(ultimoEstado.get().getPartida().getAnfitrion());
        assertEquals(1L, ultimoEstado.get().getPartida().getAnfitrion().getId());

        JugadorDTO candidato = new JugadorDTO(2L, "Eji", "avatar_2");
        partida.solicitarUnirse(candidato);
        assertEquals(2, notificaciones.get());
        PartidaDTO dtoPendiente = ultimoEstado.get().getPartida();
        assertEquals(1, dtoPendiente.getJugadores().size());
        assertEquals(1, dtoPendiente.getSolicitudesPendientes().size());
        assertFalse(dtoPendiente.getSolicitudesPendientes().get(0).isActivo());

        notificaciones.set(0);
        partida.aprobarIngreso(2L);
        assertEquals(1, notificaciones.get(), "Aprobar ingreso debe emitir exactamente una notificación");
        PartidaDTO dtoAprobado = ultimoEstado.get().getPartida();
        assertEquals(0, dtoAprobado.getSolicitudesPendientes().size());
        assertEquals(2, dtoAprobado.getJugadores().size());
        JugadorDTO jugadorAprobado = dtoAprobado.getJugadores().get(1);
        assertEquals(2L, jugadorAprobado.getId());
        assertTrue(jugadorAprobado.isActivo());
    }

    @Test
    void rechazarIngresoEliminaSolicitudPendienteSinAgregarASala() {
        IDominio dominio = DominioFactory.crear(new JugadorDTO(1L, "Ash", "avatar_1"), 4);
        AtomicInteger notificaciones = new AtomicInteger(0);
        AtomicReference<DominioDTO> ultimoEstado = new AtomicReference<>();
        dominio.suscribir(dom -> {
            notificaciones.incrementAndGet();
            ultimoEstado.set(dom);
        });

        dominio.solicitarUnirse(new JugadorDTO(2L, "Eji", "avatar_2"));
        assertEquals(1, ultimoEstado.get().getPartida().getSolicitudesPendientes().size());

        dominio.rechazarIngreso(2L);
        assertEquals(2, notificaciones.get());
        assertEquals(0, ultimoEstado.get().getPartida().getSolicitudesPendientes().size());
        assertEquals(1, ultimoEstado.get().getPartida().getJugadores().size());
    }

    @Test
    void partidaNoDisponiblePorCupoOIniciadaNoRegistraPeroNotifica() {
        Partida partidaLlena = new Partida(1);
        AtomicInteger notificaciones = new AtomicInteger(0);
        AtomicReference<DominioDTO> ultimoEstado = new AtomicReference<>();
        partidaLlena.suscribir(dom -> {
            notificaciones.incrementAndGet();
            ultimoEstado.set(dom);
        });

        partidaLlena.registrarJugador(new JugadorDTO(1L, "Ash", "avatar_1"));
        assertFalse(partidaLlena.validarPartidaDisponible());

        notificaciones.set(0);
        partidaLlena.solicitarUnirse(new JugadorDTO(2L, "Eji", "avatar_2"));
        assertEquals(1, notificaciones.get());
        assertEquals(0, ultimoEstado.get().getPartida().getSolicitudesPendientes().size());
        assertEquals(1, ultimoEstado.get().getPartida().getJugadores().size());

        IDominio dominioIniciado = DominioFactory.crear(new JugadorDTO(1L, "Ash", "avatar_1"), 4);
        AtomicInteger notifsIniciado = new AtomicInteger(0);
        AtomicReference<DominioDTO> estadoIniciado = new AtomicReference<>();
        dominioIniciado.suscribir(dom -> {
            notifsIniciado.incrementAndGet();
            estadoIniciado.set(dom);
        });
        dominioIniciado.iniciarPartida();
        dominioIniciado.solicitarUnirse(new JugadorDTO(3L, "Shorter", "avatar_3"));

        assertEquals(1, notifsIniciado.get());
        assertEquals(0, estadoIniciado.get().getPartida().getSolicitudesPendientes().size());
        assertEquals(1, estadoIniciado.get().getPartida().getJugadores().size());
    }

    @Test
    void concurrenciaMultiHiloEnFachadaPartidaRespetaMaxJugadores() throws Exception {
        IDominio dominio = DominioFactory.crear(new JugadorDTO(1L, "Anfitrion", "avatar_1"), 3);
        AtomicReference<DominioDTO> ultimo = new AtomicReference<>();
        dominio.suscribir(ultimo::set);

        int totalHilos = 8;
        CountDownLatch inicio = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(totalHilos);
        List<Future<?>> tareas = new ArrayList<>();
        try {
            for (int i = 0; i < totalHilos; i++) {
                final long id = 10L + i;
                tareas.add(pool.submit(() -> {
                    inicio.await();
                    dominio.solicitarUnirse(new JugadorDTO(id, "J-" + id, "av"));
                    dominio.aprobarIngreso(id);
                    return null;
                }));
            }
            inicio.countDown();
            for (Future<?> f : tareas) {
                f.get(5, TimeUnit.SECONDS);
            }
        } finally {
            pool.shutdownNow();
        }

        assertNotNull(ultimo.get());
        assertTrue(ultimo.get().getPartida().getJugadores().size() <= 3,
                "Nunca debe exceder maxJugadores");
        assertEquals(3, ultimo.get().getPartida().getJugadores().size());
    }
}
