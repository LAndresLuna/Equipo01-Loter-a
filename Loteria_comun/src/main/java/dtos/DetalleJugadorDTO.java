/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dtos;

/**
 *
 * @author maria
 */
public class DetalleJugadorDTO {
    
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
