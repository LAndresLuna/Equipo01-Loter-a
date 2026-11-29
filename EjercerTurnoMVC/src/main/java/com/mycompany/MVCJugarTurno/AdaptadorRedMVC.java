package com.mycompany.MVCJugarTurno;

import com.mycompany.loteria_comun.enums.NombreAccion;
import dispatcher.IDispatcher;
import dtos.CasillaDTO;
import dtos.DominioDTO;
import dtos.JugadorDTO;
import dtos.MensajeDTO;
import receptor.IReceptorExterno;
import serializadora.ISerializadora;
import serializadora.SerializadoraFactory;

/**
 * Frontera de red del subsistema MVC Jugar Turno como Fuente de Conocimiento del Blackboard.
 *
 *@author nafbr
 */
public class AdaptadorRedMVC implements IReceptorExterno, IEnviadorAccionesMVC {

    private final ModeloTablero modelo;
    private final IDispatcher dispatcher;
    private final ISerializadora serializadora;
    private final JugadorDTO jugadorLocal;
    private final String hostServidor;
    private final int puertoServidor;
    private Runnable accionDesconectar;

    public AdaptadorRedMVC(
            ModeloTablero modelo,
            IDispatcher dispatcher,
            JugadorDTO jugadorLocal,
            String hostServidor,
            int puertoServidor) {
        this(modelo, dispatcher, SerializadoraFactory.crear(), jugadorLocal, hostServidor, puertoServidor);
    }

    public AdaptadorRedMVC(
            ModeloTablero modelo,
            IDispatcher dispatcher,
            ISerializadora serializadora,
            JugadorDTO jugadorLocal,
            String hostServidor,
            int puertoServidor) {
        this.modelo = modelo;
        this.dispatcher = dispatcher;
        this.serializadora = serializadora != null ? serializadora : SerializadoraFactory.crear();
        this.jugadorLocal = jugadorLocal;
        this.hostServidor = hostServidor;
        this.puertoServidor = puertoServidor;
    }

    public void setAccionDesconectar(Runnable accionDesconectar) {
        this.accionDesconectar = accionDesconectar;
    }

    @Override
    public void enviarMarcarCasilla(dominio.Casilla casilla) {
        if (casilla == null || dispatcher == null) {
            return;
        }
        CasillaDTO dto = new CasillaDTO();
        dto.setId(casilla.getNumero() != null ? casilla.getNumero().longValue() : null);
        dto.setNumero(casilla.getNumero());
        dto.setFila(casilla.getFila());
        dto.setColumna(casilla.getColumna());

        MensajeDTO mensaje = MensajeDTO.marcarCasilla(jugadorLocal, dto);
        byte[] bytes = serializadora.serializar(mensaje);
        dispatcher.enviar(bytes, hostServidor, puertoServidor);
    }

    @Override
    public void enviarReclamarAccion(String nombreAccion) {
        if (nombreAccion == null || dispatcher == null) {
            return;
        }
        NombreAccion accionEnum = mapearAccion(nombreAccion);
        if (accionEnum == null) {
            return;
        }

        MensajeDTO mensaje = MensajeDTO.reclamarAccion(jugadorLocal, accionEnum);
        byte[] bytes = serializadora.serializar(mensaje);
        dispatcher.enviar(bytes, hostServidor, puertoServidor);
    }

    @Override
    public void registrarJugador(String ipRetorno, int puertoRetorno) {
        if (dispatcher == null) {
            return;
        }
        MensajeDTO mensaje = MensajeDTO.registrarJugador(jugadorLocal, ipRetorno, puertoRetorno);
        byte[] bytes = serializadora.serializar(mensaje);
        dispatcher.enviar(bytes, hostServidor, puertoServidor);
    }

    @Override
    public void desconectar() {
        if (accionDesconectar != null) {
            accionDesconectar.run();
        }
    }

    @Override
    public void update(byte[] mensaje) {
        DominioDTO dominio = serializadora.deserializarDominio(mensaje);
        if (dominio != null) {
            procesarEstado(dominio);
            return;
        }

        MensajeDTO mensajeDTO = serializadora.deserializar(mensaje);
        if (mensajeDTO != null && mensajeDTO.getDominio() != null) {
            procesarEstado(mensajeDTO.getDominio());
        }
    }

    private void procesarEstado(DominioDTO dominio) {
        if (modelo == null) {
            return;
        }

        if (dominio.getTarjetaActual() != null) {
            dominio.Tarjeta t = new dominio.Tarjeta(
                    dominio.getTarjetaActual().getNumero(),
                    dominio.getTarjetaActual().getNombre() != null
                            ? dominio.getTarjetaActual().getNombre().getEtiqueta()
                            : "",
                    dominio.getTarjetaActual().getImagen()
            );
            javax.swing.SwingUtilities.invokeLater(() -> modelo.setTarjetaActual(t));
        }

        if (dominio.getMensajeError() != null && !dominio.getMensajeError().isBlank()) {
            javax.swing.SwingUtilities.invokeLater(() -> modelo.setError(dominio.getMensajeError()));
        }
    }

    private NombreAccion mapearAccion(String nombre) {
        return switch (nombre.toUpperCase().trim()) {
            case "LLENA" -> NombreAccion.LLENA;
            case "CENTRO" -> NombreAccion.CENTRO;
            case "CHORRO", "LINEA", "LÍNEA" -> NombreAccion.LINEA;
            case "CUATRO ESQUINAS", "CUATRO_ESQUINAS" -> NombreAccion.CUATRO_ESQUINAS;
            default -> null;
        };
    }

    @Override
    public void iniciar() {
    }

    @Override
    public void detener() {
        desconectar();
    }
}
