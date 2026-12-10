package ensamblador;

import com.mycompany.mvc_salaespera.control.ControlSalaEspera;
import com.mycompany.mvc_salaespera.modelo.ModeloSalaEspera;
import com.mycompany.mvc_salaespera.vista.VistaSalaEspera;
import dispatcher.DispatcherFactory;
import dispatcher.IDispatcher;
import dtos.JugadorDTO;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.SwingUtilities;
import receptor.Receptor;
import serializadora.ISerializadora;
import serializadora.SerializadoraFactory;

/**
 * Ensamblador del cliente en rol Anfitrión para el Caso de Uso 2 (Sala de Espera).
 */
public class EnsambladorAnfitrionCU2 {

    private final ModeloSalaEspera modelo;
    private final ControlSalaEspera control;
    private final Receptor receptor;
    private final AtomicBoolean detenido = new AtomicBoolean(false);
    private VistaSalaEspera vista;

    private EnsambladorAnfitrionCU2(ModeloSalaEspera modelo, ControlSalaEspera control, Receptor receptor) {
        this.modelo = modelo;
        this.control = control;
        this.receptor = receptor;
    }

    public static EnsambladorAnfitrionCU2 ensamblarSinVista(
            String ipServidor,
            int puertoServidor,
            int puertoAnfitrion,
            JugadorDTO anfitrion) {
        JugadorDTO anfitrionEfectivo = normalizarAnfitrion(anfitrion);
        ISerializadora serializadora = SerializadoraFactory.crearSerializadora();
        IDispatcher dispatcher = DispatcherFactory.crear();
        ModeloSalaEspera modelo = new ModeloSalaEspera(
                dispatcher,
                serializadora,
                ipServidor,
                puertoServidor,
                anfitrionEfectivo
        );
        ControlSalaEspera control = new ControlSalaEspera(modelo);
        Receptor receptor = new Receptor(puertoAnfitrion, modelo);
        return new EnsambladorAnfitrionCU2(modelo, control, receptor);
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

    public void iniciarRed() throws IOException {
        detenido.set(false);
        receptor.iniciar();
    }

    public int getPuertoLocal() {
        return receptor.getPuertoLocal();
    }

    public void detener() {
        if (detenido.compareAndSet(false, true) && receptor != null) {
            receptor.detener();
        }
    }

    public synchronized VistaSalaEspera mostrarVista() {
        if (vista == null) {
            vista = new VistaSalaEspera(modelo, control, true);
            vista.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    detener();
                }
            });
        }
        vista.setVisible(true);
        return vista;
    }

    public ModeloSalaEspera getModelo() {
        return modelo;
    }

    public ControlSalaEspera getControl() {
        return control;
    }

    public static void main(String[] args) {
        String ipServidor = args.length > 0 ? args[0] : "127.0.0.1";
        int puertoServidor = args.length > 1 ? Integer.parseInt(args[1]) : 5000;
        int puertoAnfitrion = args.length > 2 ? Integer.parseInt(args[2]) : 5001;
        String nombreAnfitrion = args.length > 3 ? args[3] : "Anfitrión";
        long idAnfitrion = args.length > 4 ? Long.parseLong(args[4]) : 1L;

        JugadorDTO anfitrion = new JugadorDTO(idAnfitrion, nombreAnfitrion, "avatar_gallo", true);
        EnsambladorAnfitrionCU2 cliente = ensamblarSinVista(
                ipServidor, puertoServidor, puertoAnfitrion, anfitrion);
        Runtime.getRuntime().addShutdownHook(new Thread(cliente::detener, "shutdown-anfitrion-cu2"));

        try {
            cliente.iniciarRed();
            System.out.println("=== Cliente Anfitrión (Sala de Espera CU 2) ===");
            System.out.println("Anfitrión: " + nombreAnfitrion + " (id=" + idAnfitrion + ")");
            System.out.println("Escuchando en puerto TCP: " + cliente.getPuertoLocal());
            System.out.println("Servidor destino: " + ipServidor + ":" + puertoServidor);
            SwingUtilities.invokeLater(cliente::mostrarVista);
        } catch (IOException ex) {
            System.err.println("Error al iniciar cliente Anfitrión CU 2: " + ex.getMessage());
            ex.printStackTrace();
            cliente.detener();
        }
    }
}
