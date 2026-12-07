package ensamblador;

import com.mycompany.loteria_comun.enums.EstadoPartida;
import dispatcher.DispatcherFactory;
import dispatcher.IDispatcher;
import dtos.CasillaDTO;
import dtos.DominioDTO;
import dtos.EstadoActualizadoDTO;
import dtos.JugadorDTO;
import dtos.MarcarCasillaDTO;
import dtos.MensajeDTO;
import dtos.RegistrarJugadorDTO;
import java.io.IOException;
import java.net.ServerSocket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import receptor.IReceptorExterno;
import receptor.Receptor;
import serializadora.ISerializadora;
import serializadora.SerializadoraFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IntegracionServidorTest {

    private static int puertoLibre() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    private static DominioDTO esperarEstadoCon(
            BlockingQueue<DominioDTO> cola,
            java.util.function.Predicate<DominioDTO> condicion) throws InterruptedException {
        long limite = System.currentTimeMillis() + 5000;
        while (System.currentTimeMillis() < limite) {
            DominioDTO dto = cola.poll(300, TimeUnit.MILLISECONDS);
            if (dto != null && condicion.test(dto)) {
                return dto;
            }
        }
        return null;
    }

    private static IReceptorExterno crearReceptorEstado(
            ISerializadora serializadora,
            BlockingQueue<DominioDTO> estados) {
        return bytes -> {
            MensajeDTO m = serializadora.deserializar(bytes);
            if (m instanceof EstadoActualizadoDTO estado && estado.getDominio() != null) {
                estados.add(estado.getDominio());
            }
        };
    }

    @Test
    void flujoCompletoRegistroYMarcarCasillaConReceptoraYControl() throws Exception {
        int puertoServidor = puertoLibre();
        int puertoCliente1 = puertoLibre();
        int puertoCliente2 = puertoLibre();

        ISerializadora serializadora = SerializadoraFactory.crearSerializadora();
        BlockingQueue<DominioDTO> estadosC1 = new LinkedBlockingQueue<>();
        BlockingQueue<DominioDTO> estadosC2 = new LinkedBlockingQueue<>();

        IReceptorExterno receptorC1 = crearReceptorEstado(serializadora, estadosC1);
        IReceptorExterno receptorC2 = crearReceptorEstado(serializadora, estadosC2);

        JugadorDTO j1 = new JugadorDTO(101L, "Maria", "avatar_1");
        JugadorDTO j2 = new JugadorDTO(202L, "Nafi", "avatar_2");

        Ensamblador servidor = Ensamblador.EnsambladorClienteRemoto(
                puertoServidor, "localhost", puertoCliente1, j1, null);
        servidor.agregarClienteRemoto(j2, "localhost", puertoCliente2);

        Receptor netC1 = new Receptor(puertoCliente1, receptorC1);
        Receptor netC2 = new Receptor(puertoCliente2, receptorC2);

        try {
            servidor.iniciar();
            netC1.iniciar();
            netC2.iniciar();

            IDispatcher dispC1 = DispatcherFactory.crear("localhost", puertoServidor);
            IDispatcher dispC2 = DispatcherFactory.crear("localhost", puertoServidor);

            dispC1.enviar(serializadora.serializar(new RegistrarJugadorDTO(j1, "localhost", puertoCliente1)));
            DominioDTO estadoTrasJ1 = esperarEstadoCon(estadosC1,
                    d -> d.getPartida() != null && d.getPartida().getJugadores().size() == 1);
            assertNotNull(estadoTrasJ1);
            assertEquals(EstadoPartida.EN_CURSO, estadoTrasJ1.getEstado());

            dispC2.enviar(serializadora.serializar(new RegistrarJugadorDTO(j2, "localhost", puertoCliente2)));
            DominioDTO estadoTrasJ2 = esperarEstadoCon(estadosC2,
                    d -> d.getPartida() != null && d.getPartida().getJugadores().size() == 2);
            assertNotNull(estadoTrasJ2);

            CasillaDTO casillaObjetivo = estadoTrasJ2.getPartida().getJugadores().stream()
                    .filter(j -> Long.valueOf(101L).equals(j.getId()))
                    .findFirst().orElseThrow()
                    .getDetalle().getCarta().getCasillas().get(0);

            DominioDTO estadoConTarjeta = null;
            for (int intento = 0; intento < 54; intento++) {
                estadosC1.clear();
                servidor.getDominio().sacarTarjeta();
                DominioDTO recibido = esperarEstadoCon(estadosC1, d -> d.getTarjetaActual() != null);
                assertNotNull(recibido, "El cliente debe recibir el estado de la tarjeta cantada");
                if (casillaObjetivo.getNumero().equals(recibido.getTarjetaActual().getNumero())) {
                    estadoConTarjeta = recibido;
                    break;
                }
            }
            assertNotNull(estadoConTarjeta, "Debe salir la tarjeta de la casilla objetivo");

            dispC1.enviar(serializadora.serializar(new MarcarCasillaDTO(casillaObjetivo, j1)));

            DominioDTO estadoMarcado = esperarEstadoCon(estadosC2, d -> d.getPartida().getJugadores().stream()
                    .filter(j -> Long.valueOf(101L).equals(j.getId()))
                    .flatMap(j -> j.getDetalle().getCarta().getCasillas().stream())
                    .anyMatch(c -> c.getId().equals(casillaObjetivo.getId()) && c.isMarcada()));
            assertNotNull(estadoMarcado);
            assertTrue(estadoMarcado.getPartida().getJugadores().stream()
                    .filter(j -> Long.valueOf(101L).equals(j.getId()))
                    .flatMap(j -> j.getDetalle().getCarta().getCasillas().stream())
                    .anyMatch(c -> c.getId().equals(casillaObjetivo.getId()) && c.isMarcada()));
        } finally {
            netC1.detener();
            netC2.detener();
            servidor.detener();
        }
    }
}
