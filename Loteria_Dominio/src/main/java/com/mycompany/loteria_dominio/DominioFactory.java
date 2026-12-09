/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.loteria_dominio;

import dtos.JugadorDTO;

/**
 * Fábrica para crear instancias del Blackboard ({@link IDominio}).
 *
 * @author maria
 */
public class DominioFactory {

    public static IDominio crear() {
        return new FachadaPartida(new Partida());
    }

    public static IDominio crear(int maxJugadores) {
        return new FachadaPartida(new Partida(maxJugadores));
    }

    public static IDominio crear(JugadorDTO anfitrion, int maxJugadores) {
        Partida partida = new Partida(maxJugadores);
        if (anfitrion != null) {
            partida.registrarJugador(anfitrion);
        }
        return new FachadaPartida(partida);
    }

    public static IDominio crear(Partida partida) {
        return new FachadaPartida(partida != null ? partida : new Partida());
    }
}
