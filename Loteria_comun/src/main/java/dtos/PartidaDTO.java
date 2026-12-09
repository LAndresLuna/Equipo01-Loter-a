/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dtos;

import java.io.Serializable;
import java.util.List;

/**
 *
 * @author maria
 */
public class PartidaDTO implements Serializable {

    private static final long serialVersionUID = 1L;
    
    // pensando si el dto también debería tener la lista de jugadores...? Sí :)
    private List<AccionDTO> acciones;
    private List<JugadorDTO> jugadores;
    private JugadorDTO ganador;
    private List<JugadorDTO> solicitudesPendientes;
    private JugadorDTO anfitrion;
    
    public PartidaDTO(){}

    public PartidaDTO(List<AccionDTO> acciones, List<JugadorDTO> jugadores, JugadorDTO ganador) {
        this.acciones = acciones;
        this.jugadores = jugadores;
        this.ganador = ganador;
    }

    public PartidaDTO(
            List<AccionDTO> acciones,
            List<JugadorDTO> jugadores,
            JugadorDTO ganador,
            List<JugadorDTO> solicitudesPendientes,
            JugadorDTO anfitrion) {
        this.acciones = acciones;
        this.jugadores = jugadores;
        this.ganador = ganador;
        this.solicitudesPendientes = solicitudesPendientes;
        this.anfitrion = anfitrion;
    }
    
    public List<AccionDTO> getAcciones(){ return acciones; }
    
    public void setAcciones(List<AccionDTO> acciones){ this.acciones = acciones; }

    public List<JugadorDTO> getJugadores() { return jugadores; }

    public void setJugadores(List<JugadorDTO> jugadores) { this.jugadores = jugadores; }
    
    public JugadorDTO getGanador(){ return ganador; }

    public void setGanador(JugadorDTO ganador) { this.ganador = ganador; }

    public List<JugadorDTO> getSolicitudesPendientes() { return solicitudesPendientes; }

    public void setSolicitudesPendientes(List<JugadorDTO> solicitudesPendientes) {
        this.solicitudesPendientes = solicitudesPendientes;
    }

    public JugadorDTO getAnfitrion() { return anfitrion; }

    public void setAnfitrion(JugadorDTO anfitrion) { this.anfitrion = anfitrion; }
}
