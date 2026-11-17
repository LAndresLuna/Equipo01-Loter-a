/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dispatcher;

import cola.IObserverCola;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;

/**
 *
 * @author maria
 */
class ClienteTCP implements IObserverCola {

    private String host;
    private int puerto;
    
    public ClienteTCP(String host, int puerto){
        this.host = host;
        this.puerto = puerto;
    }
    
    private void enviar(byte[] info){
        try(Socket socketClienteTCP = new Socket(host, puerto);
            OutputStream out = socketClienteTCP.getOutputStream()) {
            out.write(info);
            out.flush();
            socketClienteTCP.close();
        } catch(IOException e){
            // no se envío el mensaje
            // aquí tengo duda si deberíamos tener un tiempo límite para esperar en el socket y no dejar al resto en pausa
        }
    }
    
    @Override
    public void update(byte[] mensaje){
        enviar(mensaje);
    }
    
}
