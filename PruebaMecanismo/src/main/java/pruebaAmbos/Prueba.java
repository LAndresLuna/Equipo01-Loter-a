/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pruebaAmbos;

import dispatcher.IDispatcher;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import receptor.IReceptorExterno;

/**
 * esta prueba es un chat jeje
 * @author maria
 */
public class Prueba implements IReceptorExterno {
    
    private String host;
    private IDispatcher dispatcher;
    private String destino;
    private int puertoDestino;
    
    public Prueba(String host, IDispatcher dispatcher, String destino, int puertoDestino){
        this.host = host;
        this.dispatcher = dispatcher;
        this.destino = destino;
        this.puertoDestino = puertoDestino;
    }
    
    public void enviar(String texto){
        dispatcher.enviar(Serializador.serializar(texto), destino, puertoDestino);
    }
    
    @Override
    public void update(byte[] mensaje){
        System.out.println("[" + host + "] recibió: " + Serializador.deserializar(mensaje));
    }
    
    public void ejecutarChat() throws IOException {
        System.out.println("[" + host + "] escriba un mensaje o mande una línea vacía para terminar el chat: ");
        BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in));
        String mensaje;
        while((mensaje = teclado.readLine()) != null && !mensaje.isEmpty()){
            enviar(mensaje);
        }
    }

    // aquí no hacen nada y de hecho quería sacar estos métodos del diagrama xq pues solo se inicializa y se detiene
    // pero estaba tratando de respetar las decisiones de mi yo del pasado.
    @Override
    public void iniciar() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void detener() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
