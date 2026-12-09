package com.mycompany.loteria_dominio;

import com.mycompany.loteria_comun.enums.NombreAccion;
import dtos.CasillaDTO;
import dtos.JugadorDTO;

/**
 * 
 * @author equipo
 */

class FachadaPartida implements IDominio {

    private Partida partida;
    
    public FachadaPartida(Partida partida){
        this.partida = partida;
    }
    
    @Override
    public synchronized void registrarJugador(JugadorDTO jugador) {
        partida.registrarJugador(jugador);
    }

    @Override
    public synchronized void sacarTarjeta() {
        partida.sacarTarjeta();
    }

    @Override
    public synchronized void marcarCasilla(CasillaDTO casilla, JugadorDTO jugador) {
        partida.marcarCasilla(casilla.getId(), jugador.getId());
    }

    @Override
    public synchronized void reclamarAccion(NombreAccion accion, JugadorDTO jugador) {
        partida.reclamarAccion(accion, jugador.getId());
    }
    
    @Override
    public synchronized void suscribir(IObserverDominio s){
        partida.suscribir(s);
    }

    @Override
    public synchronized void solicitarUnirse(JugadorDTO jugador) {
        partida.solicitarUnirse(jugador);
    }

    @Override
    public synchronized void aprobarIngreso(Long idJugador) {
        partida.aprobarIngreso(idJugador);
    }

    @Override
    public synchronized void rechazarIngreso(Long idJugador) {
        partida.rechazarIngreso(idJugador);
    }

    @Override
    public synchronized void iniciarPartida() {
        partida.iniciarPartida();
    }
    
}