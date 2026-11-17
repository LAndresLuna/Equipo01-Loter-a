/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package receptor;

import cola.ColaMensajes;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 
 * @author maria
 */
class ServidorTCP implements Runnable {
    
    private int puerto;
    private ColaMensajes colaDestino;
    private ExecutorService clientes = Executors.newCachedThreadPool(); 
    private ServerSocket socketServerTCP;
    private boolean activo;
    
    public ServidorTCP(int puerto, ColaMensajes colaDestino){
        this.puerto = puerto;
        this.colaDestino = colaDestino;
    }
    
    public void abrir() throws IOException{
        activo = true;
        this.socketServerTCP = new ServerSocket(puerto);
    }
    
    @Override
    public void run(){
        while(activo){
            try{
                Socket s = socketServerTCP.accept();
                clientes.submit(() -> atender(s));
            } catch(IOException e){
                if(activo){
                    e.printStackTrace();
                }
            }
        }
    }
    
    public void atender(Socket s){
        try(Socket socket = s){
            byte[] mensaje = socket.getInputStream().readAllBytes();
            if(mensaje.length > 0){
                colaDestino.agregar(mensaje);
            }
        } catch(IOException e){
            // se vayó la conexión
        }
    }
    
    public void cerrar(){
        activo = false;
        try {
            if(socketServerTCP != null){
                socketServerTCP.close();
            }
        } catch(IOException e){}
        clientes.shutdownNow();
    }

}
