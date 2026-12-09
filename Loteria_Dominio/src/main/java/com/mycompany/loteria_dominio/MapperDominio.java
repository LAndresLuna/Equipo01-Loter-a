package com.mycompany.loteria_dominio;

import com.mycompany.loteria_comun.enums.EstadoPartida;
import dtos.AccionDTO;
import dtos.CartaDTO;
import dtos.CasillaDTO;
import dtos.DetalleJugadorDTO;
import dtos.DominioDTO;
import dtos.JugadorDTO;
import dtos.PartidaDTO;
import dtos.TarjetaDTO;
import java.util.ArrayList;
import java.util.List;

/**
 * Mapper que transforma entre entidades del Dominio (Partida, Jugador, Casilla...)
 * y los Data Transfer Objects (DominioDTO, PartidaDTO...), garantizando bajo
 * acoplamiento y alta cohesión.
 */
public class MapperDominio {

    public static TarjetaDTO aTarjetaDTO(Tarjeta t) {
        if (t == null) return null;
        return new TarjetaDTO(t.getNumero(), t.getNombre(), t.getImagen());
    }

    public static CasillaDTO aCasillaDTO(Casilla c) {
        if (c == null) return null;
        CasillaDTO dto = new CasillaDTO();
        dto.setId(c.getNumero());
        dto.setNumero((int) c.getNumero());
        dto.setNombre(c.getNombre());
        dto.setImagen(c.getImagen());
        dto.setMarcada(c.isMarcada());
        dto.setFila(c.getFila());
        dto.setColumna(c.getColumna());
        return dto;
    }

    public static CartaDTO aCartaDTO(Carta carta) {
        if (carta == null) return null;
        List<CasillaDTO> casillasDTO = new ArrayList<>();
        for (Casilla c : carta.getCasillas()) {
            casillasDTO.add(aCasillaDTO(c));
        }
        return new CartaDTO((long) carta.getNumeroTablero(), carta.getNumeroTablero(), carta.getImgTablero(), casillasDTO);
    }

    public static JugadorDTO aJugadorDTO(Jugador j) {
        if (j == null) return null;
        JugadorDTO dto = new JugadorDTO(j.getId(), j.getNombre(), j.getImagen());
        dto.setActivo(j.isActivo());
        dto.setGanador(j.isGanador());
        if (j.getDetalle() != null) {
            CartaDTO cartaDTO = aCartaDTO(j.getDetalle().getCarta());
            dto.setDetalle(new DetalleJugadorDTO(j.getDetalle().getPuntaje(), cartaDTO));
        }
        return dto;
    }

    public static AccionDTO aAccionDTO(Accion a) {
        if (a == null) return null;
        return new AccionDTO(a.getNombre(), a.getPuntaje(), a.isRealized());
    }

    public static PartidaDTO aPartidaDTO(Partida p) {
        if (p == null) return null;
        List<JugadorDTO> jugadoresDTO = new ArrayList<>();
        if (p.getJugadores() != null) {
            for (Jugador j : p.getJugadores()) {
                jugadoresDTO.add(aJugadorDTO(j));
            }
        }

        List<AccionDTO> accionesDTO = new ArrayList<>();
        if (p.getAcciones() != null) {
            for (Accion a : p.getAcciones()) {
                accionesDTO.add(aAccionDTO(a));
            }
        }

        JugadorDTO ganadorDTO = aJugadorDTO(p.getGanador());
        List<JugadorDTO> solicitudesDTO = new ArrayList<>();
        if (p.getSolicitudesPendientes() != null) {
            for (Jugador j : p.getSolicitudesPendientes()) {
                solicitudesDTO.add(aJugadorDTO(j));
            }
        }
        JugadorDTO anfitrionDTO = aJugadorDTO(p.getAnfitrion());
        return new PartidaDTO(accionesDTO, jugadoresDTO, ganadorDTO, solicitudesDTO, anfitrionDTO);
    }

    public static DominioDTO aDominioDTO(Partida p, Tarjeta tarjetaActual, String error, boolean terminada) {
        PartidaDTO partidaDTO = aPartidaDTO(p);
        TarjetaDTO tarjetaDTO = aTarjetaDTO(tarjetaActual);
        JugadorDTO ganadorDTO = p != null ? aJugadorDTO(p.getGanador()) : null;
        EstadoPartida estado = p != null && p.getEstado() != null
                ? p.getEstado()
                : (terminada ? EstadoPartida.TERMINADA : EstadoPartida.EN_CURSO);
        return new DominioDTO(ganadorDTO, partidaDTO, tarjetaDTO, error, terminada, estado);
    }
}
