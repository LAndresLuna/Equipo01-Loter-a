/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pruebaAmbos;

import java.io.IOException;

/**
 *
 * @author maria
 */
public class Chat2 {
    
    public static void main(String[] args) throws IOException {
        int puertoPropio = 5001;
        int puertoDestino = 5000;
        String destino = "localhost";
        
        Ensamblador ensamblador = new Ensamblador();
        Prueba p = ensamblador.Ensamblar("chat2", puertoPropio, destino, puertoDestino);
        
        ensamblador.iniciar();
        System.out.println("Escuchando en " + puertoPropio + " al destino -> " + destino + ": " + puertoDestino);
        p.ejecutarChat();
        ensamblador.detener();
    }
}
