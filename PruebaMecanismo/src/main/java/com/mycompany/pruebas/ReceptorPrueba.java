/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pruebas;

import java.nio.charset.StandardCharsets;
import receptor.IReceptorExterno;

/**
 *
 * @author maria
 */
public class ReceptorPrueba implements IReceptorExterno {
    
    private String nombre;
    
    public ReceptorPrueba(String nombre){
        this.nombre = nombre;
    }
    @Override
    public void iniciar() {
        System.out.println("[" + nombre + "] iniciado!");
    }
    
    @Override
    public void detener(){
        System.out.println("[" + nombre + "] detenido!");
    }
    
    @Override
    public void update(byte[] mensaje){
        System.out.println("[" + nombre + "] recibió: " + new String(mensaje, StandardCharsets.UTF_8));
    }
}
