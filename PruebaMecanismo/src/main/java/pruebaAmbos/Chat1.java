/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pruebaAmbos;

import java.io.IOException;

/**
 * ejecuten el chat1 y el chat 2 al mismo tiempo para que prueben el cómo se 
 * manda mensajes
 * @author maria
 */
public class Chat1 {
    
    public static void main(String[] args) throws IOException {
        int puertoPropio = 5000;
        int puertoDestino = 5001;
        String destino = "localhost";
        
        Ensamblador ensamblador = new Ensamblador();
        Prueba p = ensamblador.Ensamblar("chat1", puertoPropio, destino, puertoDestino);
        
        ensamblador.iniciar();
        System.out.println("Escuchando en " + puertoPropio + " al destino -> " + destino + ": " + puertoDestino);
        p.ejecutarChat();
        ensamblador.detener();
    }
}
