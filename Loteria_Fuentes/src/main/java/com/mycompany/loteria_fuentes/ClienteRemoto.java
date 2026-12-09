/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.loteria_fuentes;

import com.mycompany.loteria_comun.enums.TipoMensaje;
import com.mycompany.loteria_dominio.IDominio;
import com.mycompany.loteria_interceptorared.IFuenteEntregable;
import dispatcher.IDispatcher;
import dtos.DominioDTO;
import dtos.EstadoActualizadoDTO;
import dtos.JugadorDTO;
import dtos.MarcarCasillaDTO;
import dtos.MensajeDTO;
import dtos.PartidaDTO;
import dtos.ReclamarAccionDTO;
import dtos.RegistrarJugadorDTO;
import dtos.SolicitudIngresoDTO;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import serializadora.ISerializadora;

/**
 * Fuente de conocimiento que representa a un cliente conectado al servidor Blackboard.
 *
 * @author maria
 */
public class ClienteRemoto extends FuenteConocimiento implements IFuenteNotificable, IFuenteEntregable {

    private JugadorDTO jugador;
    private final ISerializadora serializador;
    private IDispatcher dispatcher;
    private MensajeDTO mensajeActual;
    private String ip;
    private int puerto = -1;
    private final Set<Long> solicitudesNotificadas = ConcurrentHashMap.newKeySet();
    private volatile List<Long> ultimosJugadoresSala;
    private volatile boolean modoJuegoCu1;

    public ClienteRemoto(JugadorDTO j, ISerializadora s, IDominio dominio) {
        this(j, s, dominio, null, null, -1);
        this.modoJuegoCu1 = true;
    }

    public ClienteRemoto(
            JugadorDTO j,
            ISerializadora s,
            IDominio dominio,
            IDispatcher dispatcher,
            String ip,
            int puerto) {
        super(dominio);
        this.jugador = j;
        this.serializador = s;
        this.dispatcher = dispatcher;
        this.ip = ip;
        this.puerto = puerto;
        this.ultimosJugadoresSala = (j != null && j.getId() != null)
                ? List.of(j.getId())
                : List.of();
        this.modoJuegoCu1 = false;
    }

    public void setDispatcher(IDispatcher d) {
        this.dispatcher = d;
    }

    public void setDestinoRed(String ip, int puerto) {
        this.ip = ip;
        this.puerto = puerto;
    }

    public String getIp() {
        return ip;
    }

    public int getPuerto() {
        return puerto;
    }

    public JugadorDTO getJugador() {
        return jugador;
    }

    public void iniciar() {
        // Punto de extensión para inicialización de sesión remota.
    }

    public void inicializarJugadoresEnSala(List<JugadorDTO> jugadoresActuales) {
        this.ultimosJugadoresSala = extraerIds(jugadoresActuales);
    }

    @Override
    protected void ejecutar() {
        switch (mensajeActual) {
            case RegistrarJugadorDTO reg -> {
                this.modoJuegoCu1 = true;
                JugadorDTO jugadorEfectivo = resolverJugador(reg.getJugador());
                if (jugadorEfectivo != null) {
                    this.jugador = jugadorEfectivo;
                }
                dominio.registrarJugador(jugadorEfectivo);
            }
            case MarcarCasillaDTO marcar -> {
                this.modoJuegoCu1 = true;
                dominio.marcarCasilla(marcar.getCasilla(), resolverJugador(marcar.getJugador()));
            }
            case ReclamarAccionDTO reclamar -> {
                this.modoJuegoCu1 = true;
                dominio.reclamarAccion(reclamar.getAccion(), resolverJugador(reclamar.getJugador()));
            }
            case SolicitudIngresoDTO solicitud -> procesarSolicitudCu2(solicitud);
            case null, default -> {
            }
        }
    }

    private void procesarSolicitudCu2(SolicitudIngresoDTO solicitud) {
        Long idEvaluado = solicitud.getSolicitante() != null ? solicitud.getSolicitante().getId() : null;
        if (idEvaluado == null) {
            return;
        }
        if (solicitud.getTipoMensaje() == TipoMensaje.APROBAR_INGRESO) {
            dominio.aprobarIngreso(idEvaluado);
        } else if (solicitud.getTipoMensaje() == TipoMensaje.RECHAZAR_INGRESO) {
            dominio.rechazarIngreso(idEvaluado);
        }
    }

    private JugadorDTO resolverJugador(JugadorDTO jugadorEvento) {
        return jugadorEvento != null ? jugadorEvento : jugador;
    }

    @Override
    public void notificarCambio(DominioDTO dominioDto) {
        if (dispatcher == null || dominioDto == null) {
            return;
        }
        PartidaDTO partida = dominioDto.getPartida();
        if (partida != null) {
            notificarSolicitudesAlAnfitrion(partida);
            notificarActualizacionSala(partida);
        }
        if (modoJuegoCu1
                || !tieneDestinoCu2()
                || dominioDto.getTarjetaActual() != null
                || dominioDto.isPartidaTerminada()
                || dominioDto.getIdJugadorError() != null) {
            despacharBytes(serializador.serializar(new EstadoActualizadoDTO(dominioDto)));
        }
    }

    private void notificarSolicitudesAlAnfitrion(PartidaDTO partida) {
        Long idLocal = getIdJugador();
        if (idLocal == null || partida.getAnfitrion() == null || !idLocal.equals(partida.getAnfitrion().getId())) {
            return;
        }
        List<JugadorDTO> pendientes = partida.getSolicitudesPendientes();
        Set<Long> idsPendientesActuales = new HashSet<>();
        if (pendientes != null) {
            for (JugadorDTO p : pendientes) {
                if (p != null && p.getId() != null) {
                    idsPendientesActuales.add(p.getId());
                }
            }
        }
        solicitudesNotificadas.retainAll(idsPendientesActuales);
        if (pendientes == null) {
            return;
        }
        for (JugadorDTO pendiente : pendientes) {
            if (pendiente == null || pendiente.getId() == null) {
                continue;
            }
            if (solicitudesNotificadas.add(pendiente.getId())) {
                SolicitudIngresoDTO notificacion = new SolicitudIngresoDTO(
                        TipoMensaje.SOLICITAR_UNIRSE,
                        "Solicitud de ingreso pendiente",
                        idLocal,
                        pendiente,
                        partida.getJugadores(),
                        ip,
                        puerto
                );
                despacharBytes(serializador.serializar(notificacion));
            }
        }
    }

    private void notificarActualizacionSala(PartidaDTO partida) {
        if (!tieneDestinoCu2() || partida.getJugadores() == null) {
            return;
        }
        List<Long> idsActuales = extraerIds(partida.getJugadores());
        if (!idsActuales.equals(ultimosJugadoresSala)) {
            ultimosJugadoresSala = idsActuales;
            SolicitudIngresoDTO actualizacion = new SolicitudIngresoDTO(
                    TipoMensaje.SALA_ACTUALIZADA,
                    "Sala de espera actualizada",
                    getIdJugador(),
                    jugador,
                    partida.getJugadores(),
                    ip,
                    puerto
            );
            despacharBytes(serializador.serializar(actualizacion));
        }
    }

    private boolean tieneDestinoCu2() {
        return ip != null && !ip.isBlank() && puerto > 0;
    }

    private void despacharBytes(byte[] datos) {
        if (dispatcher == null || datos == null) {
            return;
        }
        if (tieneDestinoCu2()) {
            dispatcher.enviar(datos, ip, puerto);
        } else {
            dispatcher.enviar(datos);
        }
    }

    private static List<Long> extraerIds(List<JugadorDTO> lista) {
        if (lista == null || lista.isEmpty()) {
            return List.of();
        }
        List<Long> ids = new ArrayList<>(lista.size());
        for (JugadorDTO j : lista) {
            if (j != null && j.getId() != null) {
                ids.add(j.getId());
            }
        }
        return ids;
    }

    @Override
    public void notificarLlegada(byte[] mensaje) {
        mensajeActual = serializador.deserializar(mensaje);
        ejecutar();
    }

    @Override
    public Long getIdJugador() {
        return jugador != null ? jugador.getId() : null;
    }
}
