/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dtos;

import java.util.List;

/**
 *
 * @author maria
 */
public class PartidaDTO {
    
    // pensando si el dto también debería tener la lista de jugadores...?
    private List<AccionDTO> acciones;
    private JugadorDTO ganador;
    
    public PartidaDTO(){}
    
    public List<AccionDTO> getAcciones(){ return acciones; }
    
    public void setAcciones(List<AccionDTO> acciones){ this.acciones = acciones; }
    
    public JugadorDTO getGanador(){ return ganador; }
}
