/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.loteria_fuentes;

import com.mycompany.loteria_dominio.IDominio;
import com.mycompany.loteria_interceptorared.IFuenteEntregable;
import dispatcher.IDispatcher;
import dtos.DominioDTO;
import dtos.JugadorDTO;
import dtos.MensajeDTO;
import serializadora.ISerializadora;

/**
 *
 * @author maria
 */
public class ClienteRemoto extends FuenteConocimiento implements IFuenteNotificable, IFuenteEntregable {
    
    private JugadorDTO jugador;
    private final ISerializadora serializadora;
    private IDispatcher dispatcher;
    private MensajeDTO mensajeActual;
    
    public ClienteRemoto(JugadorDTO j, ISerializadora s, IDominio dominio){
        super(dominio);
        jugador = j;
        serializadora = s;
    }
    
    public void setDispatcher(IDispatcher d){
        dispatcher = d;
    }
    
    @Override
    protected void ejecutar(){
        if (mensajeActual == null || mensajeActual.getTipo() == null) {
            return;
        }
        JugadorDTO jugadorEfectivo = mensajeActual.getJugador() != null ? mensajeActual.getJugador() : jugador;
        switch(mensajeActual.getTipo()) {
            // esto está mal. si el cliente ni existe cómo se va a registrar ?
            case REGISTRAR_JUGADOR -> {
                if (jugadorEfectivo != null) {
                    this.jugador = jugadorEfectivo;
                }
                dominio.registrarJugador(jugadorEfectivo);
            }
            case MARCAR_CASILLA -> dominio.marcarCasilla(mensajeActual.getCasilla(), jugadorEfectivo);
            case RECLAMAR_ACCION -> dominio.reclamarAccion(mensajeActual.getAccion(), jugadorEfectivo);
            default -> {
            }
        }
    }
    
    @Override
    public void notificarCambio(DominioDTO dominio){
        dispatcher.enviar(serializadora.serializar(MensajeDTO.estado(dominio)));
    }

    @Override
    public void notificarLlegada(byte[] mensaje) {
        mensajeActual = serializadora.deserializar(mensaje);
        ejecutar();
    }

    @Override
    public Long getIdJugador() {
        return jugador.getId();
    }
}
