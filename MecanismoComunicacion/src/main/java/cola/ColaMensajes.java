/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cola;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;

/**
 *
 * @author maria
 */
public class ColaMensajes {
    
    private BlockingQueue<byte[]> cola;
    private Thread hiloEnvio;
    private List<IObserverCola> suscriptores;
    
    public ColaMensajes(){
        cola = new LinkedBlockingQueue<>();
        suscriptores = new CopyOnWriteArrayList<>(); 
        hiloEnvio = new Thread(this::despachar, "hilo-envio-cola");
        hiloEnvio.setDaemon(true);
        hiloEnvio.start();
    }
    
    public void suscribir(IObserverCola s){
        suscriptores.add(s);
    }
    
    private void notificar(byte[] mensaje) {
        for (IObserverCola s : suscriptores) {
            try {
                s.update(mensaje);
            } catch (RuntimeException e) {
                e.printStackTrace();
            }
        }
    }
    
    public void agregar(byte[] mensaje){
        cola.add(mensaje);
    }
    
    private void despachar(){
        try{
            while(!Thread.currentThread().isInterrupted()){
                byte[] mensaje = cola.take();
                notificar(mensaje);
            }
        } catch(InterruptedException e){
            Thread.currentThread().interrupt();
        }
    }
    
    public void cerrar(){
        hiloEnvio.interrupt();
    }
}
