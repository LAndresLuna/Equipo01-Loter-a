/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package receptor;

import cola.ColaMensajes;
import cola.IObserverCola;
import java.io.IOException;

/**
 *
 * @author maria
 */
public class Receptor implements IObserverCola {
    
    private ColaMensajes cola;
    private ServidorTCP servidor;
    private Thread hiloServidor;
    private IReceptorExterno receptor;
    
    public Receptor(int puerto, IReceptorExterno receptor){
        this.receptor = receptor;
        cola = new ColaMensajes();
        servidor = new ServidorTCP(puerto, cola);
        cola.suscribir(this);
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

    @Override
    public void update(byte[] mensaje) {
        if (receptor != null) {
            receptor.update(mensaje);
        }
    }
}
