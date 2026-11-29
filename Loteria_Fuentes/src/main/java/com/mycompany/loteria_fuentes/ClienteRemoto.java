/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.loteria_fuentes;

import com.mycompany.loteria_dominio.IDominio;
import dispatcher.IDispatcher;
import dtos.DominioDTO;
import dtos.JugadorDTO;
import dtos.MensajeDTO;
import receptor.IReceptorExterno;
import serializadora.ISerializadora;

/**
 *
 * @author maria
 */
public class ClienteRemoto extends FuenteConocimiento implements IFuenteNotificable, IReceptorExterno {
    
    private final JugadorDTO jugador;
    private final ISerializadora serializadora;
    private IDispatcher dispatcher;
    private MensajeDTO mensajeActual;
    
    public ClienteRemoto(JugadorDTO j, ISerializadora s, IDominio dominio){
        super(dominio);
        jugador = j;
        serializadora = s;
    }

    public ClienteRemoto(IDominio dominio, IDispatcher dispatcher, ISerializadora serializadora, String hostCliente, int puertoCliente) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
    
    public void setDispatcher(IDispatcher d){
        dispatcher = d;
    }
    
    @Override
    protected void ejecutar(){
        switch(mensajeActual.getTipo()) {
            case MARCAR_CASILLA -> dominio.marcarCasilla(mensajeActual.getCasilla(), jugador);
            case RECLAMAR_ACCION -> dominio.reclamarAccion(mensajeActual.getAccion(), jugador);
        }
    }
    
    @Override
    public void notificarCambio(DominioDTO dominio){
        dispatcher.enviar(serializadora.serializar(MensajeDTO.estado(dominio)));
    }
    
    @Override
    public void update(byte[] mensaje){
        mensajeActual = serializadora.deserializar(mensaje);
        ejecutar();
    }
}
