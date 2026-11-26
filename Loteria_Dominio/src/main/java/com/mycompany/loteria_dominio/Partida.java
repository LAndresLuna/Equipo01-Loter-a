/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.loteria_dominio;

import com.mycompany.loteria_comun.enums.NombreAccion;
import dtos.DominioDTO;
import java.util.List;

/**
 *
 * @author maria
 */
public class Partida {
    
    private List<Jugador> jugadores;
    private List<Accion> acciones;
    private List<IObserverDominio> suscriptores;
    private Jugador ganador;
    private DominioDTO dominio;
    private Mazo mazo;
    private MazoTirado tirado;
    
    public Partida(){}
    
    public void suscribir(IObserverDominio s){
        suscriptores.add(s);
    }
    
    public void sacarTarjeta(){
        Tarjeta t = mazo.getTarjetaRandom();
        tirado.addTarjetaMazo(t);
        // aquí debería modificar el dominioDTO pero aún no determinó bien
        // cómo estará compuesta esa dto...
        notificar();
    }
    
    public void notificar(){
        for(IObserverDominio s: suscriptores){
            s.alCambiarEstado(dominio);
        }
    }
    
    public Jugador getJugador(Long id){
        for(Jugador j : jugadores){
            if(j.getId() == id){
                return j;
            }
        }
        
        return null;
    }
    
    public void reclamarAccion(NombreAccion accion, Long idJugador){
        Accion accionReclamada = null;
        for(Accion a : acciones){
            if(a.getNombre().name().equals(accion.name())){
                accionReclamada = a;
            }
        }
        boolean realizada = accionReclamada.isRealized();
        if(!realizada){
            Jugador j = getJugador(idJugador);
            j.reclamarAccion(accionReclamada);
            accionReclamada.setRealizada();
            if(accionReclamada.getNombre() == NombreAccion.LLENA){
                terminarPartida();
                ganador = j;
            }
        } else {
            // lo que sucede con el dominioDTO cuando esa acción ya se hizo
        }
        notificar();
    }
    
    public void marcarCasilla(Long idCasilla, Long idJugador){
        Tarjeta t = tirado.getUltimaTarjeta();
        Jugador j = getJugador(idJugador);
        boolean exito = j.marcarCasilla(idCasilla, t);
        if(exito){
            // las modificaciones al dominiodto si sí se marcó la casilla
        } else {
            // las modificaciones al dominiodto si no se marcó la casilla
        }
        notificar();
    }
    
    public void terminarPartida(){}
    
}
