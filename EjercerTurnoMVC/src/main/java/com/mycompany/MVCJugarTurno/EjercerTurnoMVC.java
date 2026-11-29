/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.MVCJugarTurno;

import dtos.JugadorDTO;
import ensamblador.EnsambladorMVCJugarTurno;
import java.io.IOException;
import javax.swing.SwingUtilities;

/**
 * Punto de entrada del Programa Cliente (MVC Jugar Turno — Fuente de Conocimiento remota).
 * @author maria
 */
public class EjercerTurnoMVC {

    public static void main(String[] args) {
        String hostServidor = args.length > 0 ? args[0] : "localhost";
        int puertoServidor = args.length > 1 ? Integer.parseInt(args[1]) : 7000;
        int puertoLocalCliente = args.length > 2 ? Integer.parseInt(args[2]) : 7001;
        String nombreJugador = args.length > 3 ? args[3] : "Ash Lynx";

        JugadorDTO jugadorLocal = new JugadorDTO(1L, nombreJugador, "avatar_local");

        SwingUtilities.invokeLater(() -> {
            EnsambladorMVCJugarTurno ensamblador = new EnsambladorMVCJugarTurno(
                    hostServidor, puertoServidor, puertoLocalCliente, jugadorLocal
            );
            try {
                ensamblador.iniciar("localhost", puertoLocalCliente);
                System.out.println("Cliente MVC Jugar Turno iniciado");
                System.out.println("Jugador: " + nombreJugador);
                System.out.println("Escuchando en puerto local: " + puertoLocalCliente);
                System.out.println("Conectado a servidor Blackboard: " + hostServidor + ":" + puertoServidor);
            } catch (IOException ex) {
                System.err.println("Error al iniciar el cliente MVC: " + ex.getMessage());
                ex.printStackTrace();
            }
        });
    }
}
