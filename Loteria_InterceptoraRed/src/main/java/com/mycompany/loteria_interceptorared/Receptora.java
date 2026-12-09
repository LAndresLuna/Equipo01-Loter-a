package com.mycompany.loteria_interceptorared;

import com.mycompany.loteria_comun.enums.TipoMensaje;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import receptor.IReceptorExterno;
import serializadora.IDeserializadoraParcial;

/**
 * Interceptor de mensajes entrantes desde la red que enruta solicitudes de
 * ingreso hacia {@code ingresadora} y el resto de mensajes hacia la fuente
 * entregable correspondiente al jugador emisor.
 *
 * @author maria
 */
public class Receptora implements IReceptorExterno {

    private final List<IFuenteEntregable> clientes;
    private final IDeserializadoraParcial deserializadora;
    private volatile IFuenteEntregable ingresadora;

    public Receptora(IDeserializadoraParcial deserializadora) {
        this(deserializadora, null);
    }

    public Receptora(IDeserializadoraParcial deserializadora, IFuenteEntregable ingresadora) {
        this.deserializadora = deserializadora;
        this.clientes = new CopyOnWriteArrayList<>();
        this.ingresadora = ingresadora;
    }

    public void setIngresadora(IFuenteEntregable ingresadora) {
        this.ingresadora = ingresadora;
    }

    public IFuenteEntregable getIngresadora() {
        return ingresadora;
    }

    @Override
    public void update(byte[] mensaje) {
        if (mensaje == null || mensaje.length == 0 || deserializadora == null) {
            return;
        }
        TipoMensaje tipo;
        try {
            tipo = deserializadora.extraerTipo(mensaje);
        } catch (RuntimeException ex) {
            return;
        }
        if (tipo == TipoMensaje.SOLICITAR_UNIRSE) {
            IFuenteEntregable destinoIngreso = this.ingresadora;
            if (destinoIngreso != null) {
                destinoIngreso.notificarLlegada(mensaje);
            }
            return;
        }
        Long idJugador;
        try {
            idJugador = deserializadora.extraerJugador(mensaje);
        } catch (RuntimeException ex) {
            return;
        }
        if (idJugador == null) {
            return;
        }
        for (IFuenteEntregable f : clientes) {
            if (idJugador.equals(f.getIdJugador())) {
                f.notificarLlegada(mensaje);
                return;
            }
        }
    }

    public synchronized void agregarFuente(IFuenteEntregable f) {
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
