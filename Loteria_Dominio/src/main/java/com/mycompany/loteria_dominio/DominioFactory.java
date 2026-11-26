/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.loteria_dominio;

/**
 *
 * @author maria
 */
public class DominioFactory {
    
    public static IDominio crear(){
        return new FachadaPartida(new Partida());
    }
}
