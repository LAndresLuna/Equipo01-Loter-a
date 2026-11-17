/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pruebaRecibir;

import com.mycompany.pruebas.ReceptorPrueba;
import java.io.IOException;
import receptor.Receptor;

/**
 * Aquí se usa el receptor del mecanismo de comunicación para probar que
 * reciba mensajes
 * @author maria
 */
public class PruebaRecibir {
    
    public static void main(String[] args) throws IOException {
        Receptor receptor = new Receptor(6000, new ReceptorPrueba("receptor"));
        receptor.iniciar();
        System.out.println("Receptor que escucha desde 6000.");
    }
}
