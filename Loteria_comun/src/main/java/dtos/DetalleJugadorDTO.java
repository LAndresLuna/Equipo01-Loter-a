/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dtos;

import java.io.Serializable;

/**
 *
 * @author maria
 */
public class DetalleJugadorDTO implements Serializable {

    private static final long serialVersionUID = 1L;
    
    private Integer puntaje;
    private CartaDTO carta;
    
    public DetalleJugadorDTO(){}

    public DetalleJugadorDTO(Integer puntaje, CartaDTO carta) {
        this.puntaje = puntaje;
        this.carta = carta;
    }
    
    public Integer getPuntaje(){ return puntaje; }
    
    public void setPuntaje(Integer puntaje){ this.puntaje = puntaje; }
    
    public CartaDTO getCarta(){ return carta; }
    
    public void setCarta(CartaDTO carta){ this.carta = carta; }
}
