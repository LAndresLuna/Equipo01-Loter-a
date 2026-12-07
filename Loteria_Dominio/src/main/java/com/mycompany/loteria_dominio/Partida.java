package com.mycompany.loteria_dominio;

import com.mycompany.loteria_comun.enums.EstadoPartida;
import com.mycompany.loteria_comun.enums.NombreAccion;
import dtos.DominioDTO;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad Blackboard de la partida.
 */
class Partida {
    
    private final List<Jugador> jugadores = new ArrayList<>();
    private final List<Accion> acciones = new ArrayList<>();
    private final List<IObserverDominio> suscriptores = new ArrayList<>();
    private Jugador ganador;
    private DominioDTO dominio;
    private final Mazo mazo;
    private final MazoTirado tirado;
    private boolean terminada;
    private EstadoPartida estado = EstadoPartida.EN_CURSO;
    private String ultimoError = "";
    private Long idJugadorError;
    
    public Partida() {
        this.mazo = new Mazo(CatalogoLoteria.todas());
        this.mazo.barajar();
        this.tirado = new MazoTirado();
        this.acciones.addAll(CatalogoLoteria.accionesPorDefecto());
        actualizarDominioDTO();
    }

    public Partida(List<Jugador> jugadoresIniciales) {
        this();
        if (jugadoresIniciales != null) {
            this.jugadores.addAll(jugadoresIniciales);
        }
        actualizarDominioDTO();
    }

    public void agregarJugador(Jugador j) {
        if (j != null) {
            jugadores.add(j);
            actualizarDominioDTO();
            notificar();
        }
    }

    public void registrarJugador(dtos.JugadorDTO dto) {
        if (dto == null) {
            return;
        }
        long id = dto.getId() != null ? dto.getId() : (long) (jugadores.size() + 1);
        Jugador existente = getJugador(id);
        if (existente != null) {
            existente.setActivo(true);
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
        ultimoError = "";
        idJugadorError = null;
        actualizarDominioDTO();
        notificar();
    }

    public List<Jugador> getJugadores() {
        return jugadores;
    }

    public List<Accion> getAcciones() {
        return acciones;
    }

    public Jugador getGanador() {
        return ganador;
    }

    public boolean isTerminada() {
        return terminada;
    }

    public EstadoPartida getEstado() {
        return estado;
    }

    public Tarjeta getUltimaTarjeta() {
        return tirado.getUltimaTarjeta();
    }
    
    public void suscribir(IObserverDominio s) {
        if (s != null && !suscriptores.contains(s)) {
            suscriptores.add(s);
        }
    }
    
    public Tarjeta sacarTarjeta() {
        if (mazo.estaVacio()) {
            terminarPartida();
            return null;
        }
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
    
    public Jugador getJugador(Long id) {
        if (id == null) return null;
        for (Jugador j : jugadores) {
            if (j.getId() == id) {
                return j;
            }
        }
        return null;
    }
    
    public void reclamarAccion(NombreAccion accion, Long idJugador) {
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
    
    public void marcarCasilla(Long idCasilla, Long idJugador) {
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
    
    public void terminarPartida() {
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
