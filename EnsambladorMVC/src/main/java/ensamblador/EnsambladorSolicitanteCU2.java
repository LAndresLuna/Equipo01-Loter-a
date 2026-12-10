package ensamblador;

import com.mycompany.mvc_salaespera.control.ControlSalaEspera;
import com.mycompany.mvc_salaespera.modelo.ModeloSalaEspera;
import com.mycompany.mvc_salaespera.vista.VistaSalaEspera;
import com.mycompany.mvc_unirsepartida.control.ControlUnirsePartida;
import com.mycompany.mvc_unirsepartida.modelo.ModeloUnirsePartida;
import com.mycompany.mvc_unirsepartida.vista.VistaUnirsePartida;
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
 * Ensamblador del cliente Solicitante para el Caso de Uso 2, con transición limpia de
 * {@link ReceptorDelegado} desde {@link ModeloUnirsePartida} hacia {@link ModeloSalaEspera}.
 */
public class EnsambladorSolicitanteCU2 {

    private final IDispatcher dispatcher;
    private final ISerializadora serializadora;
    private final String ipServidor;
    private final int puertoServidor;
    private final ReceptorDelegado receptorDelegado;
    private final ModeloUnirsePartida modeloUnirse;
    private final ControlUnirsePartida controlUnirse;
    private final Receptor receptor;
    private final AtomicBoolean detenido = new AtomicBoolean(false);
    private volatile boolean enTransicion = false;

    private volatile ModeloSalaEspera modeloSala;
    private volatile ControlSalaEspera controlSala;
    private VistaUnirsePartida vistaUnirse;
    private VistaSalaEspera vistaSala;

    private EnsambladorSolicitanteCU2(
            IDispatcher dispatcher,
            ISerializadora serializadora,
            String ipServidor,
            int puertoServidor,
            ReceptorDelegado receptorDelegado,
            ModeloUnirsePartida modeloUnirse,
            ControlUnirsePartida controlUnirse,
            Receptor receptor) {
        this.dispatcher = dispatcher;
        this.serializadora = serializadora;
        this.ipServidor = ipServidor;
        this.puertoServidor = puertoServidor;
        this.receptorDelegado = receptorDelegado;
        this.modeloUnirse = modeloUnirse;
        this.controlUnirse = controlUnirse;
        this.receptor = receptor;

        this.modeloUnirse.suscribir(m -> {
            if (m != null && m.isSolicitudAprobada()) {
                transicionarModeloASalaEspera();
            }
        });
    }

    public static EnsambladorSolicitanteCU2 ensamblarSinVista(
            String ipServidor,
            int puertoServidor,
            String ipLocal,
            int puertoLocal) {
        ISerializadora serializadora = SerializadoraFactory.crearSerializadora();
        IDispatcher dispatcher = DispatcherFactory.crear();
        ReceptorDelegado delegado = new ReceptorDelegado();
        ModeloUnirsePartida modeloUnirse = new ModeloUnirsePartida(
                dispatcher, serializadora, ipServidor, puertoServidor, ipLocal, puertoLocal);
        ControlUnirsePartida controlUnirse = new ControlUnirsePartida(modeloUnirse);
        delegado.cambiarDestino(modeloUnirse);
        Receptor receptor = new Receptor(puertoLocal, delegado);

        return new EnsambladorSolicitanteCU2(
                dispatcher,
                serializadora,
                ipServidor,
                puertoServidor,
                delegado,
                modeloUnirse,
                controlUnirse,
                receptor
        );
    }

    public void iniciarRed() throws IOException {
        detenido.set(false);
        receptor.iniciar();
        modeloUnirse.setPuertoLocal(receptor.getPuertoLocal());
    }

    public synchronized ModeloSalaEspera transicionarModeloASalaEspera() {
        if (modeloSala == null) {
            JugadorDTO local = modeloUnirse.getJugadorLocal();
            Long idLocal = local != null ? local.getId() : null;
            modeloSala = new ModeloSalaEspera(
                    dispatcher,
                    serializadora,
                    ipServidor,
                    puertoServidor,
                    idLocal,
                    modeloUnirse.getJugadoresEnSala()
            );
            controlSala = new ControlSalaEspera(modeloSala);
            receptorDelegado.cambiarDestino(modeloSala);
        }
        return modeloSala;
    }

    public synchronized VistaUnirsePartida mostrarVista() {
        if (vistaUnirse == null) {
            vistaUnirse = new VistaUnirsePartida(modeloUnirse, controlUnirse, modelo -> {
                enTransicion = true;
                ModeloSalaEspera sala = transicionarModeloASalaEspera();
                if (vistaSala == null) {
                    vistaSala = new VistaSalaEspera(sala, controlSala, false);
                    vistaSala.addWindowListener(new WindowAdapter() {
                        @Override
                        public void windowClosed(WindowEvent e) {
                            detener();
                        }
                    });
                }
                vistaSala.setVisible(true);
            });
            vistaUnirse.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    if (!enTransicion) {
                        detener();
                    }
                }
            });
        }
        vistaUnirse.iniciar();
        return vistaUnirse;
    }

    public int getPuertoLocal() {
        return receptor.getPuertoLocal();
    }

    public ModeloUnirsePartida getModeloUnirse() {
        return modeloUnirse;
    }

    public ControlUnirsePartida getControlUnirse() {
        return controlUnirse;
    }

    public ModeloSalaEspera getModeloSala() {
        return modeloSala;
    }

    public ControlSalaEspera getControlSala() {
        return controlSala;
    }

    public ReceptorDelegado getReceptorDelegado() {
        return receptorDelegado;
    }

    public void detener() {
        if (detenido.compareAndSet(false, true) && receptor != null) {
            receptor.detener();
        }
    }

    public static void main(String[] args) {
        String ipServidor = args.length > 0 ? args[0] : "127.0.0.1";
        int puertoServidor = args.length > 1 ? Integer.parseInt(args[1]) : 5000;
        int puertoLocal = args.length > 2 ? Integer.parseInt(args[2]) : 0;
        String ipLocal = args.length > 3 ? args[3] : "127.0.0.1";

        EnsambladorSolicitanteCU2 cliente = ensamblarSinVista(
                ipServidor, puertoServidor, ipLocal, puertoLocal);
        Runtime.getRuntime().addShutdownHook(new Thread(cliente::detener, "shutdown-solicitante-cu2"));

        try {
            cliente.iniciarRed();
            System.out.println("=== Cliente Solicitante (Unirse a Partida CU 2) ===");
            System.out.println("Escuchando en " + ipLocal + ":" + cliente.getPuertoLocal());
            System.out.println("Servidor destino: " + ipServidor + ":" + puertoServidor);
            SwingUtilities.invokeLater(cliente::mostrarVista);
        } catch (IOException ex) {
            System.err.println("Error al iniciar cliente Solicitante CU 2: " + ex.getMessage());
            ex.printStackTrace();
            cliente.detener();
        }
    }
}
