/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pruebaEnviar;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Esta clase es para probar que el mecanismo manda mensajes a un receptor
 * que no implementa el mecanismo.
 * @author maria
 */
public class ServidorPrueba {
    
    public static void main(String args[]) throws IOException {
        int puerto = 5000;
        try(ServerSocket server = new ServerSocket(puerto)) {
            System.out.println("ServidorPrueba escuchando en " + puerto);
            while(true) {
                try(Socket s = server.accept()) {
                    byte[] info = s.getInputStream().readAllBytes();
                    System.out.println("Llegó: " + new String(info, StandardCharsets.UTF_8));
                }
            }
        }
    }
}
