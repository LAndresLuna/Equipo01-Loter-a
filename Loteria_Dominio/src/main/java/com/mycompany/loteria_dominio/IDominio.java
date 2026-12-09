package com.mycompany.loteria_dominio;

import com.mycompany.loteria_comun.enums.NombreAccion;
import dtos.CasillaDTO;
import dtos.JugadorDTO;



/** Lo que las fuentes de conocimiento ven del blackboard. */
public interface IDominio {
    
    public void registrarJugador(JugadorDTO jugador);

    public void sacarTarjeta();
    
    public void marcarCasilla(CasillaDTO casilla, JugadorDTO jugador);
    
    public void reclamarAccion(NombreAccion accion, JugadorDTO jugador);
    
    public void suscribir(IObserverDominio s);

    public void solicitarUnirse(JugadorDTO jugador);

    public void aprobarIngreso(Long idJugador);

    public void rechazarIngreso(Long idJugador);

    public default void iniciarPartida() {
    }
}
