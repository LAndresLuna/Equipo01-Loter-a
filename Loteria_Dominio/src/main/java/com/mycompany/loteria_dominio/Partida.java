package com.mycompany.loteria_dominio;

import com.mycompany.loteria_comun.enums.NombreAccion;
import dtos.DominioDTO;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad Blackboard de la partida.
 */
public class Partida {
    
    private final List<Jugador> jugadores = new ArrayList<>();
    private final List<Accion> acciones = new ArrayList<>();
    private final List<IObserverDominio> suscriptores = new ArrayList<>();
    private Jugador ganador;
    private DominioDTO dominio;
    private final Mazo mazo;
    private final MazoTirado tirado;
    private boolean terminada;
    private String ultimoError = "";
    
    public Partida() {
        this.mazo = new Mazo(CatalogoLoteria.todas());
        this.mazo.barajar();
        this.tirado = new MazoTirado();
        this.acciones.addAll(CatalogoLoteria.accionesPorDefecto());
        actualizarDominioDTO();
    }

    public Partida(List<Jugador> jugadoresIniciales) {
        this();
        if (jugadoresIniciales != null) {
            this.jugadores.addAll(jugadoresIniciales);
        }
        actualizarDominioDTO();
    }

    public void agregarJugador(Jugador j) {
        if (j != null) {
            jugadores.add(j);
            actualizarDominioDTO();
            notificar();
        }
    }

    public List<Jugador> getJugadores() {
        return jugadores;
    }

    public List<Accion> getAcciones() {
        return acciones;
    }

    public Jugador getGanador() {
        return ganador;
    }

    public boolean isTerminada() {
        return terminada;
    }

    public Tarjeta getUltimaTarjeta() {
        return tirado.getUltimaTarjeta();
    }
    
    public void suscribir(IObserverDominio s) {
        if (s != null && !suscriptores.contains(s)) {
            suscriptores.add(s);
        }
    }
    
    public void sacarTarjeta() {
        if (mazo.estaVacio()) {
            terminarPartida();
            return;
        }
        Tarjeta t = mazo.getTarjetaRandom();
        mazo.removeTarjeta(t);
        tirado.addTarjetaMazo(t);
        ultimoError = "";
        actualizarDominioDTO();
        notificar();
    }
    
    public void notificar() {
        for (IObserverDominio s : suscriptores) {
            s.alCambiarEstado(dominio);
        }
    }
    
    public Jugador getJugador(Long id) {
        if (id == null) return null;
        for (Jugador j : jugadores) {
            if (j.getId() == id) {
                return j;
            }
        }
        return null;
    }
    
    public void reclamarAccion(NombreAccion accion, Long idJugador) {
        Accion accionReclamada = null;
        for (Accion a : acciones) {
            if (a.getNombre() == accion) {
                accionReclamada = a;
                break;
            }
        }
        if (accionReclamada != null && !accionReclamada.isRealized()) {
            Jugador j = getJugador(idJugador);
            if (j != null && j.reclamarAccion(accionReclamada)) {
                ultimoError = "";
                if (accionReclamada.getNombre() == NombreAccion.LLENA) {
                    terminarPartida();
                    ganador = j;
                    j.setGanador();
                }
            } else {
                ultimoError = "PuntajeNoValido: no cumple el patrón";
            }
        } else {
            ultimoError = "PuntajeNoValido: acción ya reclamada o desconocida";
        }
        actualizarDominioDTO();
        notificar();
    }
    
    public void marcarCasilla(Long idCasilla, Long idJugador) {
        Tarjeta t = tirado.getUltimaTarjeta();
        Jugador j = getJugador(idJugador);
        if (j != null && t != null && idCasilla != null) {
            boolean exito = j.marcarCasilla(idCasilla, t);
            if (exito) {
                ultimoError = "";
            } else {
                ultimoError = "CasillaEquivocada: no coincide con la tarjeta cantada";
            }
        } else {
            ultimoError = "Error al marcar casilla: jugador o tarjeta inválidos";
        }
        actualizarDominioDTO();
        notificar();
    }
    
    public void terminarPartida() {
        this.terminada = true;
        actualizarDominioDTO();
        notificar();
    }

    private void actualizarDominioDTO() {
        this.dominio = MapperDominio.aDominioDTO(this, tirado.getUltimaTarjeta(), ultimoError, terminada);
    }
}
