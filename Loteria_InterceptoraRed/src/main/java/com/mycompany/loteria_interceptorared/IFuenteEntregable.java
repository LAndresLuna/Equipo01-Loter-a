/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.loteria_interceptorared;

/**
 *
 * @author maria
 */
public interface IFuenteEntregable {
    
    public void notificarLlegada(byte[] mensaje);
    
    public Long getIdJugador();
}
