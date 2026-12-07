/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.loteria_fuentes;

import com.mycompany.loteria_dominio.IDominio;
import com.mycompany.loteria_interceptorared.IFuenteEntregable;
import dispatcher.IDispatcher;
import dtos.DominioDTO;
import dtos.EstadoActualizadoDTO;
import dtos.JugadorDTO;
import dtos.MarcarCasillaDTO;
import dtos.MensajeDTO;
import dtos.ReclamarAccionDTO;
import dtos.RegistrarJugadorDTO;
import serializadora.ISerializadora;

/**
 *
 * @author maria
 */
public class ClienteRemoto extends FuenteConocimiento implements IFuenteNotificable, IFuenteEntregable {
    
    private JugadorDTO jugador;
    private final ISerializadora serializador;
    private IDispatcher dispatcher;
    private MensajeDTO mensajeActual;
    
    public ClienteRemoto(JugadorDTO j, ISerializadora s, IDominio dominio){
        super(dominio);
        jugador = j;
        serializador = s;
    }
    
    public void setDispatcher(IDispatcher d){
        dispatcher = d;
    }
    
    @Override
    protected void ejecutar(){
        switch (mensajeActual) {
            case RegistrarJugadorDTO reg -> {
                JugadorDTO jugadorEfectivo = resolverJugador(reg.getJugador());
                if (jugadorEfectivo != null) {
                    this.jugador = jugadorEfectivo;
                }
                dominio.registrarJugador(jugadorEfectivo);
            }
            case MarcarCasillaDTO marcar ->
                    dominio.marcarCasilla(marcar.getCasilla(), resolverJugador(marcar.getJugador()));
            case ReclamarAccionDTO reclamar ->
                    dominio.reclamarAccion(reclamar.getAccion(), resolverJugador(reclamar.getJugador()));
            case null, default -> {
            }
        }
    }

    private JugadorDTO resolverJugador(JugadorDTO jugadorEvento) {
        return jugadorEvento != null ? jugadorEvento : jugador;
    }
    
    @Override
    public void notificarCambio(DominioDTO dominio){
        if (dispatcher == null) {
            return;
        }
        dispatcher.enviar(serializador.serializar(new EstadoActualizadoDTO(dominio)));
    }

    @Override
    public void notificarLlegada(byte[] mensaje) {
        mensajeActual = serializador.deserializar(mensaje);
        ejecutar();
    }

    @Override
    public Long getIdJugador() {
        return jugador != null ? jugador.getId() : null;
    }
}
