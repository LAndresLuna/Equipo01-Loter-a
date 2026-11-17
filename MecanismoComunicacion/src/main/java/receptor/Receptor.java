/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package receptor;

import cola.ColaMensajes;
import java.io.IOException;

/**
 *
 * @author maria
 */
public class Receptor {
    
    private ColaMensajes cola;
    private ServidorTCP servidor;
    private Thread hiloServidor;
    
    public Receptor(int puerto, IReceptorExterno receptor){
        cola = new ColaMensajes();
        servidor = new ServidorTCP(puerto, cola);
        cola.suscribir(receptor);
    }
    
    public void iniciar() throws IOException {
        servidor.abrir();
        hiloServidor = new Thread(servidor, "servidor-tcp");
        hiloServidor.start();
    }
    
    public void detener(){
        servidor.cerrar();
        cola.cerrar();
    }
}
