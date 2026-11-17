/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pruebaRecibir;

import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Esta clase es para probar que el mecanismo recibe mensajes de un dispatcher 
 * q no utiliza el mecanismo q se hizo.
 * @author maria
 */
public class ClientePrueba {
    
    public static void main(String[] args) throws IOException {
        
        for(int i = 1; i <= 3; i++){
            try(Socket s = new Socket("localhost", 6000);
                    OutputStream out = s.getOutputStream()) {
                    out.write(("mensaje " + i).getBytes(StandardCharsets.UTF_8));
            }
        }
    }
}
