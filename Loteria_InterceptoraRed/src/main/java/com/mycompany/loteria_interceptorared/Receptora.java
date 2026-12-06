/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.loteria_interceptorared;

import dtos.JugadorDTO;
import java.util.ArrayList;
import java.util.List;
import receptor.IReceptorExterno;
import serializadora.IDeserializadoraParcial;

/**
 *
 * @author maria
 */
public class Receptora implements IReceptorExterno {
    
    private final List<IFuenteEntregable> clientes;
    private final IDeserializadoraParcial deserializador;
    
    public Receptora(IDeserializadoraParcial d){
        this.deserializador = d;
        this.clientes = new ArrayList<>();
    }

    @Override
    public void update(byte[] mensaje) {
        JugadorDTO j = deserializador.extraerJugador(mensaje);
        for(IFuenteEntregable f : clientes){
            if(f.getIdJugador().equals(j.getId())){
                f.notificarLlegada(mensaje);
            }
        }
    }
    
    public void agregarCliente(IFuenteEntregable f){
        clientes.add(f);
    }
}
