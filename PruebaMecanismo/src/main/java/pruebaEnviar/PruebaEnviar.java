/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pruebaEnviar;

import dispatcher.DispatcherFactory;
import dispatcher.IDispatcher;
import java.nio.charset.StandardCharsets;

/**
 *
 * @author maria
 */
public class PruebaEnviar {
    
    public static void main(String[] args) throws InterruptedException {
        IDispatcher dispatcher = DispatcherFactory.crear("localhost", 5000);
        for(int i = 1; i <= 3; i++){
            dispatcher.enviar(("mensaje " + i).getBytes(StandardCharsets.UTF_8), "localhost", 5000);
        }
        Thread.sleep(1000);
    }
}
