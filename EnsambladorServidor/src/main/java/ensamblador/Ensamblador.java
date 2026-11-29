package ensamblador;

import com.mycompany.loteria_control.Control;
import com.mycompany.loteria_dominio.DominioFactory;
import com.mycompany.loteria_dominio.IDominio;
import com.mycompany.loteria_dominio.Partida;
import com.mycompany.loteria_fuentes.ClienteRemoto;
import com.mycompany.loteria_fuentes.FuenteConocimiento;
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
    private Control control;
    private IDominio dominio;
    private Receptor receptorRed;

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
                new Partida()
        );
    }

    /**
     * Sobrecarga para ensamblar indicando el jugador y una instancia compartida
     * de Partida 
     *
     * @param puertoServidor puerto local TCP donde escucha el servidor
     * @param hostCliente host destino del cliente remoto
     * @param puertoCliente puerto destino del cliente remoto
     * @param jugadorDTO jugador asociado a la fuente remota
     * @param partida instancia de la partida Blackboard
     * @return instancia ensamblada de Ensamblador
     */
    public static Ensamblador EnsambladorClienteRemoto(
            int puertoServidor,
            String hostCliente,
            int puertoCliente,
            JugadorDTO jugadorDTO,
            Partida partida) {

        Ensamblador ensamblador = new Ensamblador();
        ensamblador.dominio = DominioFactory.crear(partida);

        ISerializadora serializadora = SerializadoraFactory.crear();
        IDispatcher dispatcher = DispatcherFactory.crear(hostCliente, puertoCliente);

        ensamblador.cliente = new ClienteRemoto(jugadorDTO, serializadora, ensamblador.dominio);
        ensamblador.cliente.setDispatcher(dispatcher);
        ensamblador.receptor = ensamblador.cliente;

        List<FuenteConocimiento> fuentes = new ArrayList<>();
        fuentes.add(ensamblador.cliente);

        List<IFuenteNotificable> notificables = new ArrayList<>();
        notificables.add(ensamblador.cliente);

        ensamblador.control = new Control(fuentes, notificables);
        partida.suscribir(ensamblador.control);

        ensamblador.receptorRed = new Receptor(puertoServidor, ensamblador.receptor);
        return ensamblador;
    }

    public void iniciar() throws IOException {
        if (receptorRed != null) {
            receptorRed.iniciar();
        }
    }

    public void detener() {
        if (receptorRed != null) {
            receptorRed.detener();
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
            System.out.println("Escuchando en puerto: " + puertoServidor);
            System.out.println("Notificando a cliente en: " + hostCliente + ":" + puertoCliente);
            System.out.println("Presiona ENTER para sacar tarjeta, o escribe 'salir' para detener.");

            try (Scanner scanner = new Scanner(System.in)) {
                while (scanner.hasNextLine()) {
                    String linea = scanner.nextLine().trim();
                    if ("salir".equalsIgnoreCase(linea)) {
                        break;
                    }
                    servidor.getDominio().sacarTarjeta();
                    System.out.println("[Blackboard] Tarjeta sacada y notificada.");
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
