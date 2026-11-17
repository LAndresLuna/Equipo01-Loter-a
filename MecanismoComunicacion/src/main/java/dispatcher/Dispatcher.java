/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dispatcher;

import cola.ColaMensajes;

/**
 *
 * @author maria
 */
class Dispatcher implements IDispatcher {
    
    /*
    debería eliminarlo ? ... por lo mismo que abre-manda-cierra tal vez no tiene mucho sentido hacerlo atributo.
    */
    private ClienteTCP cliente; 
    private ColaMensajes cola;
    
    /*
    host -> el destino de la info (la compu)
    puerto -> el destino de la info en dicha compu (la aplicación)
    */
    public Dispatcher(String host, int puerto){
        cola = new ColaMensajes();
        cliente = new ClienteTCP(host, puerto);
        cola.suscribir(cliente);
    }
    
    // en el diagrama están el ip y el puerto pero el cliente ya tiene esa info 
    // así q como q está demás
    @Override
    public void enviar(byte[] info, String ip, int puerto){
        cola.agregar(info);
    }
}
