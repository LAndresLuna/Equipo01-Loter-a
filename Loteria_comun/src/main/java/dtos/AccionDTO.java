/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dtos;

import com.mycompany.loteria_comun.enums.NombreAccion;

/**
 *
 * @author maria
 */
public class AccionDTO {
    
    private NombreAccion nombre;
    private Integer puntaje;
    private boolean realizada;
    
    public AccionDTO(){}
    
    public NombreAccion getNombre(){ return nombre; }
    
    public boolean isRealizada(){ return realizada; }
    
    public Integer getPuntaje(){ return puntaje; }
}
