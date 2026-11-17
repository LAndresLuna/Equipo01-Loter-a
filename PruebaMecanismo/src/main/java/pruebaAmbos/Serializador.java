/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pruebaAmbos;

import java.nio.charset.StandardCharsets;

/**
 *
 * @author maria
 */
public class Serializador {
    
    public static byte[] serializar(String mensaje){
        return mensaje.getBytes(StandardCharsets.UTF_8);
    }
    
    public static String deserializar(byte[] bytes){
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
