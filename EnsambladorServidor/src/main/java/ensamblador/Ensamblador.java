package ensamblador;

import com.mycompany.loteria_control.Control;
import com.mycompany.loteria_dominio.DominioFactory;
import com.mycompany.loteria_dominio.IDominio;
import com.mycompany.loteria_fuentes.ClienteRemoto;
import com.mycompany.loteria_fuentes.FuenteConocimiento;
import com.mycompany.loteria_fuentes.Griton;
import com.mycompany.loteria_fuentes.IFuenteNotificable;
import com.mycompany.loteria_interceptorared.Receptora;
import dispatcher.DispatcherFactory;
import dtos.JugadorDTO;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import receptor.IReceptorExterno;
import receptor.Receptor;
import serializadora.IDeserializadoraParcial;
import serializadora.SerializadoraFactory;

/**
 * Ensamblador del lado del Servidor (Blackboard)
 *
 * @author nafbr
 */
public class Ensamblador {

    private Receptora receptora;
    private ClienteRemoto cliente;
    private Griton griton;
    private Control control;
    private IDominio dominio;
    private Receptor receptorRed;
    // estas clases exóticas de array list es para que sean compartidas entre el control y las puedan
    // modificar mientras el gritón y la red las recorren en otros hilos.
    private final List<FuenteConocimiento> fuentes = new CopyOnWriteArrayList<>();
    private final List<IFuenteNotificable> notificables = new CopyOnWriteArrayList<>();
    private final Map<Long, ClienteRemoto> clientesPorId = new ConcurrentHashMap<>();

    private Ensamblador() {
    }

    /**
     * Ensambla el servidor Blackboard
     *
     * @param puertoServidor puerto local TCP donde escucha el servidor
     * @param hostCliente host destino del cliente remoto
     * @param puertoCliente puerto destino del cliente remoto
     * @return instancia ensamblada de Ensamblador
     */
    public static Ensamblador EnsambladorClienteRemoto(int puertoServidor, String hostCliente, int puertoCliente) {
        return EnsambladorClienteRemoto(
                puertoServidor,
                hostCliente,
                puertoCliente,
                new JugadorDTO(1L, "JugadorRemoto", "avatar_1"),
                DominioFactory.crear()
        );
    }

    /**
     * Sobrecarga para ensamblar indicando el jugador y una instancia compartida
     * de IDominio.
     *
     * @param puertoServidor puerto local TCP donde escucha el servidor
     * @param hostCliente host destino del cliente remoto
     * @param puertoCliente puerto destino del cliente remoto
     * @param jugadorDTO jugador asociado a la fuente remota
     * @param dominio instancia del dominio Blackboard
     * @return instancia ensamblada de Ensamblador
     */
    public static Ensamblador EnsambladorClienteRemoto(
            int puertoServidor,
            String hostCliente,
            int puertoCliente,
            JugadorDTO jugadorDTO,
            IDominio dominio) {

        Ensamblador ensamblador = new Ensamblador();
        ensamblador.dominio = dominio != null ? dominio : DominioFactory.crear();

        IDeserializadoraParcial deserializadora = SerializadoraFactory.crearDeserializadoraParcial();

        ensamblador.receptora = new Receptora(deserializadora);
        ensamblador.griton = new Griton(ensamblador.dominio, 10);

        ensamblador.fuentes.add(ensamblador.griton);
        ensamblador.control = new Control(ensamblador.fuentes, ensamblador.notificables);

        ensamblador.cliente = ensamblador.agregarClienteRemoto(jugadorDTO, hostCliente, puertoCliente);

        ensamblador.dominio.suscribir(ensamblador.control);

        ensamblador.receptorRed = new Receptor(puertoServidor, ensamblador.receptora);
        return ensamblador;
    }

    /**
     * Agrega una instancia adicional de Cliente remoto y un dispatcher
     * por cliente compartiendo el mismo Blackboard.
     *
     * @param jugador jugador asociado a la fuente remota
     * @param hostCliente host del cliente remoto
     * @param puertoCliente puerto de retorno del cliente remoto
     * @return ClienteRemoto registrado
     */
    public ClienteRemoto agregarClienteRemoto(JugadorDTO jugador, String hostCliente, int puertoCliente) {
        if (jugador != null && jugador.getId() != null) {
            ClienteRemoto existente = clientesPorId.get(jugador.getId());
            if (existente != null) {
                return existente;
            }
        }
        ClienteRemoto nuevo = new ClienteRemoto(jugador, SerializadoraFactory.crearSerializadora(), dominio);
        nuevo.setDispatcher(DispatcherFactory.crear(hostCliente, puertoCliente));
        receptora.agregarFuente(nuevo);
        control.suscribirFuente(nuevo);
        control.suscribirNotificable(nuevo);
        if (jugador != null && jugador.getId() != null) {
            clientesPorId.put(jugador.getId(), nuevo);
        }
        return nuevo;
    }

    public ClienteRemoto agregarClienteRemoto(String hostCliente, int puertoCliente) {
        JugadorDTO j = new JugadorDTO((long) puertoCliente, "Jugador-" + puertoCliente, "avatar_" + puertoCliente);
        return agregarClienteRemoto(j, hostCliente, puertoCliente);
    }

    public void iniciar() throws IOException {
        receptorRed.iniciar();
        if (griton != null) {
            griton.iniciar();
        }
    }

    public void detener() {
        if (griton != null) {
            griton.detener();
        }
        if (receptorRed != null) {
            receptorRed.detener();
        }
    }

    public IReceptorExterno getReceptor() {
        return receptora;
    }

    public ClienteRemoto getCliente() {
        return cliente;
    }

    public Control getControl() {
        return control;
    }

    public IDominio getDominio() {
        return dominio;
    }

    public static void main(String[] args) {
        int puertoServidor = args.length > 0 ? Integer.parseInt(args[0]) : 7000;
        String hostCliente = args.length > 1 ? args[1] : "localhost";
        int puertoCliente = args.length > 2 ? Integer.parseInt(args[2]) : 7001;

        Ensamblador servidor = Ensamblador.EnsambladorClienteRemoto(puertoServidor, hostCliente, puertoCliente);
        servidor.agregarClienteRemoto(hostCliente, puertoCliente);
        try {
            servidor.iniciar();
            System.out.println("Servidor escuchando en el puerto " + puertoServidor);
            System.out.println("Cliente 1 en Servidor:" + puertoServidor + " | Cliente:" + hostCliente + ":" + puertoCliente);
            System.out.println("Cliente 2 en Servidor:" + (puertoServidor + 10) + " | Cliente:" + hostCliente + ":" + (puertoCliente + 1));
            System.out.println("Presiona ENTER para sacar tarjeta, o escribe 'salir' para detener.");

            try (Scanner scanner = new Scanner(System.in)) {
                while (scanner.hasNextLine()) {
                    String linea = scanner.nextLine().trim();
                    if ("salir".equalsIgnoreCase(linea)) {
                        break;
                    }
                    servidor.getDominio().sacarTarjeta();
                    System.out.println(" Tarjeta sacada y notificada.");
                }
            }
        } catch (IOException ex) {
            System.err.println("Error al iniciar servidor Blackboard: " + ex.getMessage());
            ex.printStackTrace();
        } finally {
            servidor.detener();
        }
    }
}
