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
    
    public PartidaDTO(){}

    public PartidaDTO(List<AccionDTO> acciones, List<JugadorDTO> jugadores, JugadorDTO ganador) {
        this.acciones = acciones;
        this.jugadores = jugadores;
        this.ganador = ganador;
    }
    
    public List<AccionDTO> getAcciones(){ return acciones; }
    
    public void setAcciones(List<AccionDTO> acciones){ this.acciones = acciones; }

    public List<JugadorDTO> getJugadores() { return jugadores; }
    
    public JugadorDTO getGanador(){ return ganador; }
}
