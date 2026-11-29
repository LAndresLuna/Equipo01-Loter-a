//package ensamblador;
//
//import com.mycompany.loteria_dominio.Control;
//import com.mycompany.loteria_dominio.DominioFactory;
//import com.mycompany.loteria_dominio.IDominio;
//import com.mycompany.loteria_dominio.Partida;
//import com.mycompany.loteria_fuentes.ClienteRemoto;
//import dispatcher.DispatcherFactory;
//import dispatcher.IDispatcher;
//import java.io.IOException;
//import receptor.Receptor;
//import serializadora.ISerializadora;
//import serializadora.SerializadoraFactory;
//
///**
// * Ensamblador del lado del Servidor/Blackboard 
// * 
// * Conecta el cliente remoto (representación en servidor) al mecanismo de comunicación
// * (Receptor TCP para entrada y Dispatcher TCP para salida) y al Blackboard (Dominio y Control).
// * 
// * @author nafbr
// */
//public class EnsambladorClienteRemoto {
//
//    private final Receptor receptor;
//    private final ClienteRemoto clienteRemoto;
//    private final Control control;
//    private final IDominio dominio;
//
//    public EnsambladorClienteRemoto(int puertoServidor, String hostCliente, int puertoCliente) {
//        this(puertoServidor, hostCliente, puertoCliente, new Partida(), new Control());
//    }
//
//    public EnsambladorClienteRemoto(int puertoServidor, String hostCliente, int puertoCliente, Partida partida, Control control) {
//        this.dominio = DominioFactory.crear(partida);
//        this.control = control;
//
//        //Conecta a IDispatcher provisto por el Mecanismo de Comunicación
//        IDispatcher dispatcher = DispatcherFactory.crear(hostCliente, puertoCliente);
//
//        //Conecta a ISerializadora
//        ISerializadora serializadora = SerializadoraFactory.crear();
//
//        // Crear ClienteRemoto como Fuente de Conocimiento que implementa IReceptorExterno e IFuenteNotificable
//        this.clienteRemoto = new ClienteRemoto(dominio, dispatcher, serializadora, hostCliente, puertoCliente);
//
//        //Conectar ClienteRemoto al Control del Blackboard
//        this.control.registrarFuente(clienteRemoto);
//        partida.suscribir(this.control);
//
//        // Conectar ClienteRemoto al Receptor del Mecanismo de Comunicación (IReceptorExterno)
//        this.receptor = new Receptor(puertoServidor, clienteRemoto);
//    }
//
//    /**
//     * Inicia el receptor del mecanismo de comunicación para comenzar a escuchar
//     * las peticiones del cliente remoto.
//     */
//    public void iniciar() throws IOException {
//        receptor.iniciar();
//    }
//
//    /**
//     * Detiene el receptor y libera los recursos del mecanismo de comunicación.
//     */
//    public void detener() {
//        receptor.detener();
//    }
//
//    public ClienteRemoto getClienteRemoto() {
//        return clienteRemoto;
//    }
//
//    public Control getControl() {
//        return control;
//    }
//
//    public IDominio getDominio() {
//        return dominio;
//    }
//}
