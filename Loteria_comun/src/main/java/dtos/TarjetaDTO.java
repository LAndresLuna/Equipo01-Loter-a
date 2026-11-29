/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dtos;

import com.mycompany.loteria_comun.enums.NombreTarjeta;
import java.io.Serializable;

/**
 *
 * @author maria
 */
public class TarjetaDTO implements Serializable {

    private static final long serialVersionUID = 1L;
    
    private Integer numero;
    private NombreTarjeta nombre;
    private String imagen;
    
    public TarjetaDTO(){}

    public TarjetaDTO(Integer numero, NombreTarjeta nombre, String imagen) {
        this.numero = numero;
        this.nombre = nombre;
        this.imagen = imagen;
    }
    
    public Integer getNumero(){ return numero; }
    
    public void setNumero(Integer numero){ this.numero = numero; }
    
    public NombreTarjeta getNombre(){ return nombre; }
    
    public void setNombre(NombreTarjeta nombre){ this.nombre = nombre; }
    
    public String getImagen(){ return imagen; }
    
    public void setImagen(String imagen){ this.imagen = imagen; }
}
