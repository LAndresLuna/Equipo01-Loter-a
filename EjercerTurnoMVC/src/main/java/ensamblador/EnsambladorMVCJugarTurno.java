package ensamblador;

import com.mycompany.MVCJugarTurno.AdaptadorRedMVC;
import com.mycompany.MVCJugarTurno.ControlTablero;
import com.mycompany.MVCJugarTurno.IEnviadorAccionesMVC;
import com.mycompany.MVCJugarTurno.ModeloTablero;
import com.mycompany.MVCJugarTurno.VistaTablero;
import dispatcher.DispatcherFactory;
import dispatcher.IDispatcher;
import dtos.JugadorDTO;
import fachada.FachadaLoteria;
import java.io.IOException;
import receptor.IReceptorExterno;
import receptor.Receptor;
import serializadora.ISerializadora;
import serializadora.SerializadoraFactory;

/**
 * Ensamblador del lado del Cliente / MVC Jugar Turno (Fuente de Conocimiento remota) 
 *
 *@author nafbr
 */
public class EnsambladorMVCJugarTurno {

    private final Receptor receptor;
    private final AdaptadorRedMVC adaptadorRed;
    private final VistaTablero vista;
    private final ModeloTablero modelo;
    private final ControlTablero control;

    public EnsambladorMVCJugarTurno(String hostServidor, int puertoServidor, int puertoLocalCliente, JugadorDTO jugadorLocal) {
        // Instancia el modelo
        this.modelo = new ModeloTablero(new FachadaLoteria(), jugadorLocal != null ? jugadorLocal.getNombre() : "Jugador");

        // Obtiene IDispatcher (salida hacia el servidor Blackboard) e ISerializadora
        IDispatcher dispatcher = DispatcherFactory.crear(hostServidor, puertoServidor);
        ISerializadora serializadora = SerializadoraFactory.crear();

        //Crear frontera de red del MVC (realiza IReceptorExterno e IEnviadorAccionesMVC)
        this.adaptadorRed = new AdaptadorRedMVC(modelo, dispatcher, serializadora, jugadorLocal, hostServidor, puertoServidor);

        //Instanciar ControlTablero inyectando la abstracción IEnviadorAccionesMVC (DIP)
        IEnviadorAccionesMVC enviador = this.adaptadorRed;
        this.control = new ControlTablero(modelo, enviador);

        //Conectar el MVC al Receptor del Mecanismo de Comunicación vía IReceptorExterno
        IReceptorExterno receptorExterno = this.adaptadorRed;
        this.receptor = new Receptor(puertoLocalCliente, receptorExterno);
        this.adaptadorRed.setAccionDesconectar(this::detener);

        //Instanciar VistaTablero desacoplada de red (solo observa IModeloTablero e invoca ControlTablero)
        this.vista = new VistaTablero(modelo, control);
    }

    /**
     * Inicia el receptor TCP local y registra al jugador ante el servidor Blackboard (sin abrir GUI).
     */
    public void iniciarRed(String ipLocal, int puertoLocal) throws IOException {
        receptor.iniciar();
        adaptadorRed.registrarJugador(ipLocal, puertoLocal);
    }

    /**
     * Inicia la comunicación de red y muestra la vista del tablero.
     */
    public void iniciar(String ipLocal, int puertoLocal) throws IOException {
        iniciarRed(ipLocal, puertoLocal);
        vista.iniciar();
    }

    /**
     * Detiene el receptor y libera los recursos de comunicación.
     */
    public void detener() {
        receptor.detener();
    }

    public VistaTablero getVista() {
        return vista;
    }

    public ControlTablero getControl() {
        return control;
    }

    public ModeloTablero getModelo() {
        return modelo;
    }

    public AdaptadorRedMVC getAdaptadorRed() {
        return adaptadorRed;
    }
}
