/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package serializadora;

import dtos.JugadorDTO;

/**
 *
 * @author maria
 */
public interface IDeserializadoraParcial {
    
    public JugadorDTO extraerJugador(byte[] mensaje);
}
