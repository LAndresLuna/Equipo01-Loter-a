package ensamblador;

import com.mycompany.loteria_control.Control;
import com.mycompany.loteria_dominio.DominioFactory;
import com.mycompany.loteria_dominio.IDominio;
import com.mycompany.loteria_fuentes.ClienteRemoto;
import com.mycompany.loteria_fuentes.GestorIngreso;
import com.mycompany.loteria_interceptorared.Receptora;
import dispatcher.DispatcherFactory;
import dispatcher.IDispatcher;
import dtos.JugadorDTO;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;
import receptor.Receptor;
import serializadora.IDeserializadoraParcial;
import serializadora.ISerializadora;
import serializadora.SerializadoraFactory;

/**
 * Ensamblador del servidor Blackboard para el Caso de Uso 2: Solicitar Unirse a Partida.
 */
public class EnsambladorServidorCU2 {

    private final IDominio dominio;
    private final Control control;
    private final Receptora receptora;
    private final GestorIngreso gestorIngreso;
    private final ClienteRemoto clienteAnfitrion;
    private final Receptor receptorRed;
    private final AtomicBoolean detenido = new AtomicBoolean(false);

    private EnsambladorServidorCU2(
            IDominio dominio,
            Control control,
            Receptora receptora,
            GestorIngreso gestorIngreso,
            ClienteRemoto clienteAnfitrion,
            Receptor receptorRed) {
        this.dominio = dominio;
        this.control = control;
        this.receptora = receptora;
        this.gestorIngreso = gestorIngreso;
        this.clienteAnfitrion = clienteAnfitrion;
        this.receptorRed = receptorRed;
    }

    public static EnsambladorServidorCU2 ensamblar(
            int puertoServidor,
            String ipAnfitrion,
            int puertoAnfitrion) {
        return ensamblar(
                puertoServidor,
                ipAnfitrion,
                puertoAnfitrion,
                new JugadorDTO(1L, "Anfitrión", "avatar_gallo", true),
                4
        );
    }

    public static EnsambladorServidorCU2 ensamblar(
            int puertoServidor,
            String ipAnfitrion,
            int puertoAnfitrion,
            JugadorDTO anfitrion,
            int maxJugadores) {
        JugadorDTO anfitrionEfectivo = normalizarAnfitrion(anfitrion);
        IDominio dominio = DominioFactory.crear(anfitrionEfectivo, maxJugadores);
        ISerializadora serializadora = SerializadoraFactory.crearSerializadora();
        IDeserializadoraParcial deserializadora = SerializadoraFactory.crearDeserializadoraParcial();
        IDispatcher dispatcher = DispatcherFactory.crear();

        Receptora receptora = new Receptora(deserializadora);
        Control control = new Control();

        ClienteRemoto clienteAnfitrion = new ClienteRemoto(
                anfitrionEfectivo,
                serializadora,
                dominio,
                dispatcher,
                ipAnfitrion,
                puertoAnfitrion
        );
        clienteAnfitrion.inicializarJugadoresEnSala(List.of(anfitrionEfectivo));

        GestorIngreso gestorIngreso = new GestorIngreso(
                dominio,
                serializadora,
                dispatcher,
                nuevoCliente -> {
                    receptora.agregarFuente(nuevoCliente);
                    control.suscribirFuente(nuevoCliente);
                    control.suscribirNotificable(nuevoCliente);
                }
        );

        receptora.setIngresadora(gestorIngreso);
        receptora.agregarFuente(clienteAnfitrion);

        control.suscribirFuente(clienteAnfitrion);
        control.suscribirNotificable(clienteAnfitrion);
        control.suscribirFuente(gestorIngreso);
        control.suscribirNotificable(gestorIngreso);

        dominio.suscribir(control);

        Receptor receptorRed = new Receptor(puertoServidor, receptora);
        return new EnsambladorServidorCU2(
                dominio,
                control,
                receptora,
                gestorIngreso,
                clienteAnfitrion,
                receptorRed
        );
    }

    private static JugadorDTO normalizarAnfitrion(JugadorDTO anfitrion) {
        if (anfitrion == null) {
            return new JugadorDTO(1L, "Anfitrión", "avatar_gallo", true);
        }
        Long id = anfitrion.getId() != null ? anfitrion.getId() : 1L;
        String nombre = (anfitrion.getNombre() != null && !anfitrion.getNombre().isBlank())
                ? anfitrion.getNombre()
                : "Anfitrión";
        String imagen = (anfitrion.getImagen() != null && !anfitrion.getImagen().isBlank())
                ? anfitrion.getImagen()
                : "avatar_gallo";
        return new JugadorDTO(id, nombre, imagen, true);
    }

    public void iniciar() throws IOException {
        detenido.set(false);
        receptorRed.iniciar();
        gestorIngreso.iniciar();
        clienteAnfitrion.iniciar();
    }

    public int getPuertoLocal() {
        return receptorRed.getPuertoLocal();
    }

    public void detener() {
        if (detenido.compareAndSet(false, true) && receptorRed != null) {
            receptorRed.detener();
        }
    }

    public IDominio getDominio() {
        return dominio;
    }

    public Control getControl() {
        return control;
    }

    public Receptora getReceptora() {
        return receptora;
    }

    public GestorIngreso getGestorIngreso() {
        return gestorIngreso;
    }

    public ClienteRemoto getClienteAnfitrion() {
        return clienteAnfitrion;
    }

    public static void main(String[] args) {
        int puertoServidor = args.length > 0 ? Integer.parseInt(args[0]) : 5000;
        String ipAnfitrion = args.length > 1 ? args[1] : "127.0.0.1";
        int puertoAnfitrion = args.length > 2 ? Integer.parseInt(args[2]) : 5001;
        int maxJugadores = args.length > 3 ? Integer.parseInt(args[3]) : 4;
        String nombreAnfitrion = args.length > 4 ? args[4] : "Anfitrión";

        JugadorDTO anfitrion = new JugadorDTO(1L, nombreAnfitrion, "avatar_gallo", true);
        EnsambladorServidorCU2 servidor = ensamblar(
                puertoServidor, ipAnfitrion, puertoAnfitrion, anfitrion, maxJugadores);
        Runtime.getRuntime().addShutdownHook(new Thread(servidor::detener, "shutdown-servidor-cu2"));

        try {
            servidor.iniciar();
            System.out.println("=== Servidor Lotería (CU 2) ===");
            System.out.println("Escuchando en puerto TCP: " + servidor.getPuertoLocal());
            System.out.println("Anfitrión configurado: " + nombreAnfitrion
                    + " (id=1) en " + ipAnfitrion + ":" + puertoAnfitrion);
            System.out.println("Cupo máximo de jugadores: " + maxJugadores);
            System.out.println("Comandos: escribe 'iniciar' para marcar la partida como iniciada, o 'salir' para detener.");

            try (Scanner scanner = new Scanner(System.in)) {
                while (scanner.hasNextLine()) {
                    String comando = scanner.nextLine().trim();
                    if ("salir".equalsIgnoreCase(comando)) {
                        break;
                    }
                    if ("iniciar".equalsIgnoreCase(comando)) {
                        servidor.getDominio().iniciarPartida();
                        System.out.println("Partida marcada como INICIADA (nuevas solicitudes recibirán NO_DISPONIBLE).");
                    }
                }
            }
        } catch (IOException ex) {
            System.err.println("Error al iniciar servidor CU 2: " + ex.getMessage());
            ex.printStackTrace();
        } finally {
            servidor.detener();
        }
    }
}
