package com.mycompany.loteria_dominio;

import com.mycompany.loteria_comun.enums.NombreAccion;
import dtos.CasillaDTO;
import dtos.JugadorDTO;

/**
 * 
 * @author equipo
 */

public class FachadaPartida implements IDominio {

    private Partida partida;
    
    public FachadaPartida(Partida partida){
        this.partida = partida;
    }
    
    @Override
    public void sacarTarjeta() {
        partida.sacarTarjeta();
    }

    @Override
    public void marcarCasilla(CasillaDTO casilla, JugadorDTO jugador) {
        partida.marcarCasilla(casilla.getId(), jugador.getId());
    }

    @Override
    public void reclamarAccion(NombreAccion accion, JugadorDTO jugador) {
        partida.reclamarAccion(accion, jugador.getId());
    }
    
}