/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pruebaAmbos;

import dispatcher.DispatcherFactory;
import dispatcher.IDispatcher;
import java.io.IOException;
import receptor.Receptor;

/**
 *
 * @author maria
 */
public class Ensamblador {
    
    private Receptor receptor;
    
    public Prueba Ensamblar(String host, int puertoPropio, String destino, int puertoDestino){
        IDispatcher dispatcher = DispatcherFactory.crear(destino, puertoDestino);    
        
        Prueba prueba = new Prueba(host, dispatcher, destino, puertoDestino);
        
        receptor = new Receptor(puertoPropio, prueba);
        
        return prueba;
    }
    
    public void iniciar() throws IOException {
        receptor.iniciar();
    }
    
    public void detener(){
        receptor.detener();
    }
    
}
