package com.mycompany.loteria_dominio;

import com.mycompany.loteria_comun.enums.EstadoPartida;
import com.mycompany.loteria_comun.enums.NombreAccion;
import dtos.DominioDTO;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Entidad Blackboard de la partida.
 */
class Partida {

    private final List<Jugador> jugadores = new ArrayList<>();
    private final List<Accion> acciones = new ArrayList<>();
    private final List<IObserverDominio> suscriptores = new CopyOnWriteArrayList<>();
    private final List<Jugador> solicitudesPendientes = new ArrayList<>();
    private Jugador ganador;
    private Jugador anfitrion;
    private DominioDTO dominio;
    private final Mazo mazo;
    private final MazoTirado tirado;
    private boolean terminada;
    private boolean iniciada;
    private int maxJugadores = 4;
    private EstadoPartida estado = EstadoPartida.EN_CURSO;
    private String ultimoError = "";
    private Long idJugadorError;
    private long secuenciaIds = 1000L;

    public Partida() {
        this.mazo = new Mazo(CatalogoLoteria.todas());
        this.mazo.barajar();
        this.tirado = new MazoTirado();
        this.acciones.addAll(CatalogoLoteria.accionesPorDefecto());
        actualizarDominioDTO();
    }

    public Partida(int maxJugadores) {
        this();
        this.maxJugadores = maxJugadores > 0 ? maxJugadores : 4;
        actualizarDominioDTO();
    }

    public Partida(List<Jugador> jugadoresIniciales) {
        this();
        if (jugadoresIniciales != null) {
            this.jugadores.addAll(jugadoresIniciales);
            if (!this.jugadores.isEmpty()) {
                this.anfitrion = this.jugadores.get(0);
            }
        }
        actualizarDominioDTO();
    }

    private synchronized void agregarJugador(Jugador j) {
        if (j != null) {
            jugadores.add(j);
            if (anfitrion == null) {
                anfitrion = j;
            }
        }
    }

    public synchronized void registrarJugador(dtos.JugadorDTO dto) {
        if (dto == null) {
            return;
        }
        long id = dto.getId() != null ? dto.getId() : (long) (jugadores.size() + 1);
        Jugador existente = getJugador(id);
        if (existente != null) {
            existente.setActivo(true);
            if (anfitrion == null) {
                anfitrion = existente;
            }
            actualizarDominioDTO();
            notificar();
            return;
        }
        String nombre = dto.getNombre() != null && !dto.getNombre().isBlank()
                ? dto.getNombre()
                : "Jugador " + id;
        String imagen = dto.getImagen() != null ? dto.getImagen() : "avatar_" + id;
        Carta carta = new Carta(jugadores.size() + 1, CatalogoLoteria.tablaAleatoria());
        Jugador nuevo = new Jugador(id, nombre, imagen, carta);
        jugadores.add(nuevo);
        if (anfitrion == null) {
            anfitrion = nuevo;
        }
        ultimoError = "";
        idJugadorError = null;
        actualizarDominioDTO();
        notificar();
    }

    public synchronized boolean validarPartidaDisponible() {
        return !iniciada
                && !terminada
                && estado != EstadoPartida.TERMINADA
                && jugadores.size() < maxJugadores;
    }

    public synchronized void registrarSolicitud(Jugador j) {
        if (j != null) {
            j.setActivo(false);
            solicitudesPendientes.add(j);
        }
    }

    public synchronized void solicitarUnirse(dtos.JugadorDTO dto) {
        if (dto == null) {
            return;
        }
        long id = dto.getId() != null ? dto.getId() : siguienteIdUnico();
        dto.setId(id);
        String nombre = dto.getNombre() != null && !dto.getNombre().isBlank()
                ? dto.getNombre()
                : "Jugador " + id;
        String imagen = dto.getImagen() != null ? dto.getImagen() : "avatar_" + id;
        Carta carta = new Carta(
                jugadores.size() + solicitudesPendientes.size() + 1,
                CatalogoLoteria.tablaAleatoria());
        Jugador solicitante = new Jugador(id, nombre, imagen, carta, false);
        solicitarUnirse(solicitante);
    }

    public synchronized void solicitarUnirse(Jugador j) {
        if (j == null) {
            return;
        }
        boolean disponible = validarPartidaDisponible()
                && getJugador(j.getId()) == null
                && buscarSolicitudPendiente(j.getId()) == null;
        if (disponible) {
            registrarSolicitud(j);
            ultimoError = "";
            idJugadorError = null;
        }
        actualizarDominioDTO();
        notificar();
    }

    public synchronized void aprobarIngreso(Long idJugador) {
        Jugador solicitante = buscarSolicitudPendiente(idJugador);
        if (solicitante == null) {
            return;
        }
        if (!validarPartidaDisponible()) {
            eliminarSolicitud(idJugador);
            actualizarDominioDTO();
            notificar();
            return;
        }
        solicitante.activarJugador();
        eliminarSolicitud(idJugador);
        agregarJugador(solicitante);
        ultimoError = "";
        idJugadorError = null;
        actualizarDominioDTO();
        notificar();
    }

    public synchronized void rechazarIngreso(Long idJugador) {
        if (buscarSolicitudPendiente(idJugador) == null) {
            return;
        }
        eliminarSolicitud(idJugador);
        actualizarDominioDTO();
        notificar();
    }

    private void eliminarSolicitud(Long idJugador) {
        if (idJugador != null) {
            solicitudesPendientes.removeIf(j -> j.getId() == idJugador);
        }
    }

    private Jugador buscarSolicitudPendiente(Long idJugador) {
        if (idJugador == null) {
            return null;
        }
        for (Jugador j : solicitudesPendientes) {
            if (j.getId() == idJugador) {
                return j;
            }
        }
        return null;
    }

    private long siguienteIdUnico() {
        long candidato;
        do {
            candidato = ++secuenciaIds;
        } while (getJugador(candidato) != null || buscarSolicitudPendiente(candidato) != null);
        return candidato;
    }

    public synchronized List<Jugador> getJugadores() {
        return new ArrayList<>(jugadores);
    }

    public synchronized List<Jugador> getSolicitudesPendientes() {
        return new ArrayList<>(solicitudesPendientes);
    }

    public synchronized Jugador getAnfitrion() {
        return anfitrion;
    }

    public synchronized void setAnfitrion(Jugador anfitrion) {
        this.anfitrion = anfitrion;
        actualizarDominioDTO();
    }

    public synchronized int getMaxJugadores() {
        return maxJugadores;
    }

    public synchronized void setMaxJugadores(int maxJugadores) {
        if (maxJugadores > 0) {
            this.maxJugadores = maxJugadores;
        }
    }

    public synchronized boolean isIniciada() {
        return iniciada;
    }

    public synchronized void setIniciada(boolean iniciada) {
        this.iniciada = iniciada;
    }

    public synchronized void iniciarPartida() {
        this.iniciada = true;
        if (!this.terminada) {
            this.estado = EstadoPartida.EN_CURSO;
        }
        actualizarDominioDTO();
    }

    public synchronized List<Accion> getAcciones() {
        return acciones;
    }

    public synchronized Jugador getGanador() {
        return ganador;
    }

    public synchronized boolean isTerminada() {
        return terminada;
    }

    public synchronized EstadoPartida getEstado() {
        return estado;
    }

    public synchronized Tarjeta getUltimaTarjeta() {
        return tirado.getUltimaTarjeta();
    }

    public void suscribir(IObserverDominio s) {
        if (s != null && !suscriptores.contains(s)) {
            suscriptores.add(s);
        }
    }

    public synchronized Tarjeta sacarTarjeta() {
        if (mazo.estaVacio()) {
            terminarPartida();
            return null;
        }
        this.iniciada = true;
        Tarjeta t = mazo.getTarjetaRandom();
        mazo.removeTarjeta(t);
        tirado.addTarjetaMazo(t);
        ultimoError = "";
        idJugadorError = null;
        actualizarDominioDTO();
        notificar();
        return t;
    }

    private void notificar() {
        for (IObserverDominio s : suscriptores) {
            s.alCambiarEstado(dominio);
        }
    }

    public synchronized Jugador getJugador(Long id) {
        if (id == null) {
            return null;
        }
        for (Jugador j : jugadores) {
            if (j.getId() == id) {
                return j;
            }
        }
        return null;
    }

    public synchronized void reclamarAccion(NombreAccion accion, Long idJugador) {
        Accion accionReclamada = null;
        for (Accion a : acciones) {
            if (a.getNombre() == accion) {
                accionReclamada = a;
                break;
            }
        }
        if (accionReclamada != null && !accionReclamada.isRealized()) {
            Jugador j = getJugador(idJugador);
            if (j != null && j.reclamarAccion(accionReclamada)) {
                String nombreJugada = switch (accionReclamada.getNombre()) {
                    case LINEA -> "Chorro";
                    case CUATRO_ESQUINAS -> "Cuatro Esquinas";
                    case CENTRO -> "Centro";
                    case LLENA -> "Llena";
                };
                ultimoError = j.getNombre() + " reclamó " + nombreJugada
                        + " (+" + accionReclamada.getPuntaje() + " pts)";
                idJugadorError = null;
                if (accionReclamada.getNombre() == NombreAccion.LLENA) {
                    ganador = j;
                    j.setGanador();
                    terminarPartida();
                }
            } else {
                ultimoError = "No cumples con el patrón requerido para esa jugada.";
                idJugadorError = idJugador;
            }
        } else {
            ultimoError = "Esa jugada ya fue reclamada o no está disponible.";
            idJugadorError = idJugador;
        }
        actualizarDominioDTO();
        notificar();
    }

    public synchronized void marcarCasilla(Long idCasilla, Long idJugador) {
        Tarjeta t = tirado.getUltimaTarjeta();
        Jugador j = getJugador(idJugador);
        if (j != null && t != null && idCasilla != null) {
            boolean exito = j.marcarCasilla(idCasilla, t);
            if (exito) {
                ultimoError = "";
                idJugadorError = null;
            } else {
                ultimoError = "La casilla seleccionada no coincide con la tarjeta cantada.";
                idJugadorError = idJugador;
            }
        } else {
            ultimoError = "Aún no hay una tarjeta cantada válida para marcar.";
            idJugadorError = idJugador;
        }
        actualizarDominioDTO();
        notificar();
    }

    public synchronized void terminarPartida() {
        this.terminada = true;
        this.estado = EstadoPartida.TERMINADA;
        actualizarDominioDTO();
        notificar();
    }

    private void actualizarDominioDTO() {
        this.dominio = MapperDominio.aDominioDTO(this, tirado.getUltimaTarjeta(), ultimoError, terminada);
        if (this.dominio != null) {
            this.dominio.setIdJugadorError(idJugadorError);
        }
    }
}
