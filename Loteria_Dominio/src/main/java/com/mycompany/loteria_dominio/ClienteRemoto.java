package com.mycompany.loteria_dominio;

import dispatcher.IDispatcher;
import dtos.DominioDTO;
import dtos.JugadorDTO;
import dtos.MensajeDTO;
import receptor.IReceptorExterno;
import serializadora.ISerializadora;
import serializadora.SerializadoraFactory;

/**
 * ClienteRemoto: Representación de un cliente remoto como Fuente de Conocimiento
 * en el Blackboard (servidor), según los diagramas:
 * - Diagrama Componentes - V2
 * - Blackboard-Dominio-V2
 * - Diagrama Secuencia Jugar Partida
 * 
 * Responsabilidades:
 * 1. Implementa IReceptorExterno para recibir los mensajes entrantes de la red
 *    (deserializados con ISerializadora) y traducirlos a operaciones sobre el IDominio.
 * 2. Implementa IFuenteNotificable para recibir las notificaciones del Control y enviarlas
 *    hacia el cliente remoto a través del IDispatcher.
 */
public class ClienteRemoto extends FuenteConocimiento implements IReceptorExterno, IFuenteNotificable {

    private JugadorDTO jugador;
    private final IDispatcher dispatcher;
    private final ISerializadora serializadora;
    private String ipDestino;
    private int puertoDestino;

    public ClienteRemoto(IDominio dominio, IDispatcher dispatcher, String ipDestino, int puertoDestino) {
        super(dominio);
        this.dispatcher = dispatcher;
        this.ipDestino = ipDestino;
        this.puertoDestino = puertoDestino;
        this.serializadora = SerializadoraFactory.crear();
    }

    public ClienteRemoto(IDominio dominio, IDispatcher dispatcher, ISerializadora serializadora, String ipDestino, int puertoDestino) {
        super(dominio);
        this.dispatcher = dispatcher;
        this.serializadora = serializadora != null ? serializadora : SerializadoraFactory.crear();
        this.ipDestino = ipDestino;
        this.puertoDestino = puertoDestino;
    }

    public JugadorDTO getJugador() {
        return jugador;
    }

    public void setJugador(JugadorDTO jugador) {
        this.jugador = jugador;
    }

    public String getIpDestino() {
        return ipDestino;
    }

    public void setIpDestino(String ipDestino) {
        this.ipDestino = ipDestino;
    }

    public int getPuertoDestino() {
        return puertoDestino;
    }

    public void setPuertoDestino(int puertoDestino) {
        this.puertoDestino = puertoDestino;
    }

    @Override
    public void ejecutar() {
        // Ejecución delegada cuando el control la programa
    }

    @Override
    public void notificarCambio(DominioDTO dominio) {
        if (dispatcher != null && dominio != null) {
            byte[] bytes = serializadora.serializar(dominio);
            dispatcher.enviar(bytes, ipDestino, puertoDestino);
        }
    }

    @Override
    public void update(byte[] mensaje) {
        MensajeDTO dto = serializadora.deserializar(mensaje);
        if (dto == null) {
            return;
        }

        switch (dto.getTipo()) {
            case REGISTRAR_JUGADOR -> {
                if (dto.getJugador() != null) {
                    this.jugador = dto.getJugador();
                }
                if (dto.getIp() != null && !dto.getIp().isBlank()) {
                    this.ipDestino = dto.getIp();
                }
                if (dto.getPuerto() != null && dto.getPuerto() > 0) {
                    this.puertoDestino = dto.getPuerto();
                }
            }
            case MARCAR_CASILLA -> {
                JugadorDTO j = dto.getJugador() != null ? dto.getJugador() : this.jugador;
                if (dto.getCasilla() != null && j != null) {
                    dominio.marcarCasilla(dto.getCasilla(), j);
                }
            }
            case RECLAMAR_ACCION -> {
                JugadorDTO j = dto.getJugador() != null ? dto.getJugador() : this.jugador;
                if (dto.getAccion() != null && j != null) {
                    dominio.reclamarAccion(dto.getAccion(), j);
                }
            }
            default -> {
            }
        }
    }

    @Override
    public void iniciar() {
    }

    @Override
    public void detener() {
    }
}
