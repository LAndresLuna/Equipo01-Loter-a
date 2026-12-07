package com.mycompany.loteria_interceptorared;

import dtos.JugadorDTO;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import receptor.IReceptorExterno;
import serializadora.IDeserializadoraParcial;

/**
 * Interceptor de mensajes entrantes desde la red que enruta cada mensaje hacia
 * la fuente entregable correspondiente al jugador.
 *
 * @author maria
 */
public class Receptora implements IReceptorExterno {

    private final List<IFuenteEntregable> clientes;
    private final IDeserializadoraParcial deserializadora;

    public Receptora(IDeserializadoraParcial deserializadora) {
        this.deserializadora = deserializadora;
        this.clientes = new CopyOnWriteArrayList<>();
    }

    @Override
    public void update(byte[] mensaje) {
        JugadorDTO j = deserializadora.extraerJugador(mensaje);
        if (j == null || j.getId() == null) {
            return;
        }
        for (IFuenteEntregable f : clientes) {
            if (j.getId().equals(f.getIdJugador())) {
                f.notificarLlegada(mensaje);
            }
        }
    }

    public void agregarFuente(IFuenteEntregable f) {
        if (f == null) {
            return;
        }
        for (IFuenteEntregable existente : clientes) {
            if (existente == f || (f.getIdJugador() != null && f.getIdJugador().equals(existente.getIdJugador()))) {
                return;
            }
        }
        clientes.add(f);
    }
}
