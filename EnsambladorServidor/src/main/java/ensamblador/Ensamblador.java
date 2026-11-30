package ensamblador;

import com.mycompany.loteria_control.Control;
import com.mycompany.loteria_dominio.DominioFactory;
import com.mycompany.loteria_dominio.IDominio;
import com.mycompany.loteria_fuentes.ClienteRemoto;
import com.mycompany.loteria_fuentes.FuenteConocimiento;
import com.mycompany.loteria_fuentes.Griton;
import com.mycompany.loteria_fuentes.IFuenteNotificable;
import dispatcher.DispatcherFactory;
import dispatcher.IDispatcher;
import dtos.JugadorDTO;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import receptor.IReceptorExterno;
import receptor.Receptor;
import serializadora.ISerializadora;
import serializadora.SerializadoraFactory;

/**
 * Ensamblador del lado del Servidor (Blackboard)
 *
 * @author nafbr
 */
public class Ensamblador {

    private IReceptorExterno receptor;
    private ClienteRemoto cliente;
    private Griton griton;
    private Control control;
    private IDominio dominio;
    private Receptor receptorRed;
    private final List<FuenteConocimiento> fuentes = new ArrayList<>();
    private final List<IFuenteNotificable> notificables = new ArrayList<>();
    private final List<Receptor> receptoresRed = new ArrayList<>();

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

        ISerializadora serializadora = SerializadoraFactory.crear();
        IDispatcher dispatcher = DispatcherFactory.crear(hostCliente, puertoCliente);

        ensamblador.cliente = new ClienteRemoto(jugadorDTO, serializadora, ensamblador.dominio);
        ensamblador.cliente.setDispatcher(dispatcher);
        ensamblador.receptor = ensamblador.cliente;

        ensamblador.griton = new Griton(ensamblador.dominio, 10);

        ensamblador.fuentes.add(ensamblador.cliente);
        ensamblador.fuentes.add(ensamblador.griton);

        ensamblador.notificables.add(ensamblador.cliente);

        ensamblador.control = new Control(ensamblador.fuentes, ensamblador.notificables);
        ensamblador.dominio.suscribir(ensamblador.control);

        ensamblador.receptorRed = new Receptor(puertoServidor, ensamblador.receptor);
        ensamblador.receptoresRed.add(ensamblador.receptorRed);
        return ensamblador;
    }

    /**
     * Agrega una instancia adicional de Cleinte remoto un receptor y un dispatcher
     * por cliente compartiendo el mismo Blackboard.
     *
     * @param puertoServidor puerto donde escucha el servidor para este cliente
     * @param hostCliente host del cliente remoto
     * @param puertoCliente puerto de retorno del cliente remoto
     * @throws IOException si falla al abrir el receptor en puertoServidor
     */
    public void agregarClienteRemoto(int puertoServidor, String hostCliente, int puertoCliente) throws IOException {
        ISerializadora serializadora = SerializadoraFactory.crear();
        IDispatcher dispatcher = DispatcherFactory.crear(hostCliente, puertoCliente);
        JugadorDTO jugadorAdicional = new JugadorDTO((long) puertoCliente, "Majojo-" + puertoCliente, "avatar_" + puertoCliente);

        ClienteRemoto nuevoCliente = new ClienteRemoto(jugadorAdicional, serializadora, dominio);
        nuevoCliente.setDispatcher(dispatcher);
        fuentes.add(nuevoCliente);
        notificables.add(nuevoCliente);

        Receptor nuevoReceptor = new Receptor(puertoServidor, nuevoCliente);
        receptoresRed.add(nuevoReceptor);
        nuevoReceptor.iniciar();
    }

    public void iniciar() throws IOException {
        for (Receptor r : receptoresRed) {
            r.iniciar();
        }
        if (griton != null) {
            griton.iniciar();
        }
    }

    public void detener() {
        if (griton != null) {
            griton.detener();
        }
        for (Receptor r : receptoresRed) {
            r.detener();
        }
    }

    public IReceptorExterno getReceptor() {
        return receptor;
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
        try {
            servidor.iniciar();
            servidor.agregarClienteRemoto(puertoServidor + 10, hostCliente, puertoCliente + 1);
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
