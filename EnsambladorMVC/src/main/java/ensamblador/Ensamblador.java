package ensamblador;

import com.mycompany.MVCJugarTurno.AdaptadorRedMVC;
import com.mycompany.MVCJugarTurno.ControlTablero;
import com.mycompany.MVCJugarTurno.ModeloTablero;
import com.mycompany.MVCJugarTurno.VistaTablero;
import dispatcher.DispatcherFactory;
import dispatcher.IDispatcher;
import dtos.JugadorDTO;
import fachada.FachadaLoteria;
import java.io.IOException;
import javax.swing.SwingUtilities;
import receptor.Receptor;
import serializadora.ISerializadora;
import serializadora.SerializadoraFactory;

/**
 * Ensamblador del lado del Cliente (MVC Jugar Turno)
 * 
 * @author nafbr
 */
public class Ensamblador {

    private Receptor receptor;
    private ModeloTablero modelo;
    private VistaTablero vista;
    private ControlTablero control;
    private AdaptadorRedMVC adaptadorRed;

    /**
     * Ensambla el subsistema MVC Jugar Turno con el Mecanismo de Comunicación 
     * y la serializadora.
     *
     * @param hostServidor IP o host del servidor Blackboard
     * @param puertoServidor puerto TCP del servidor Blackboard
     * @param puertoLocalCliente puerto local TCP donde escucha este cliente
     * @param jugador datos del jugador local
     */
    public void EnsamblarMVCJugarTurno(
            String hostServidor,
            int puertoServidor,
            int puertoLocalCliente,
            JugadorDTO jugador) {

        String nombreJugador = jugador != null ? jugador.getNombre() : "Jugador";
        this.modelo = new ModeloTablero(new FachadaLoteria(), nombreJugador);

        IDispatcher dispatcher = DispatcherFactory.crear(hostServidor, puertoServidor);
        ISerializadora serializadora = SerializadoraFactory.crearSerializadora();

        this.adaptadorRed = new AdaptadorRedMVC(
                modelo, dispatcher, serializadora, jugador, hostServidor, puertoServidor
        );
        this.control = new ControlTablero(modelo, adaptadorRed);
        this.receptor = new Receptor(puertoLocalCliente, adaptadorRed);
        this.adaptadorRed.setAccionDesconectar(this::detener);
        this.vista = new VistaTablero(modelo, control);
    }

    public void iniciarRed(String ipLocal, int puertoLocal) throws IOException {
        if (receptor != null) {
            receptor.iniciar();
        }
        if (adaptadorRed != null) {
            adaptadorRed.registrarJugador(ipLocal, puertoLocal);
        }
    }

    public void iniciar(String ipLocal, int puertoLocal) throws IOException {
        iniciarRed(ipLocal, puertoLocal);
        if (vista != null) {
            vista.iniciar();
        }
    }

    public void detener() {
        if (receptor != null) {
            receptor.detener();
        }
    }

    public Receptor getReceptor() {
        return receptor;
    }

    public ModeloTablero getModelo() {
        return modelo;
    }

    public VistaTablero getVista() {
        return vista;
    }

    public ControlTablero getControl() {
        return control;
    }

    public AdaptadorRedMVC getAdaptadorRed() {
        return adaptadorRed;
    }

    public static void main(String[] args) {
        String hostServidor = args.length > 0 ? args[0] : "localhost";
        int puertoServidor = args.length > 1 ? Integer.parseInt(args[1]) : 7000;
        int puertoLocalCliente = args.length > 2 ? Integer.parseInt(args[2]) : 7001;
        String nombreJugador = args.length > 3 ? args[3] : "Nafitaffyy-" + puertoLocalCliente;
        long idJugador = args.length > 4 ? Long.parseLong(args[4]) : (long) puertoLocalCliente;

        JugadorDTO jugadorLocal = new JugadorDTO(idJugador, nombreJugador, "avatar_local");

        SwingUtilities.invokeLater(() -> {
            Ensamblador ensamblador = new Ensamblador();
            ensamblador.EnsamblarMVCJugarTurno(hostServidor, puertoServidor, puertoLocalCliente, jugadorLocal);
            try {
                ensamblador.iniciar("localhost", puertoLocalCliente);
                System.out.println("Jugador: " + nombreJugador);
                System.out.println("Escuchando en puerto local: " + puertoLocalCliente);
                System.out.println("Conectado a servidor: " + hostServidor + ":" + puertoServidor);
            } catch (IOException ex) {
                System.err.println("Error al iniciar cliente MVC: " + ex.getMessage());
                ex.printStackTrace();
            }
        });
    }
}
