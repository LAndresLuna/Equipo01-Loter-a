package com.mycompany.loteria_dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Las tarjetas que ya se cantaron, en orden.
 *
 * @author nafbr
 */
class MazoTirado {

    private final List<Tarjeta> listaTarjetas = new ArrayList<>();
    private Integer cantidadTarjetas = 0;
    private Tarjeta ultimaTarjeta;

    public void addTarjetaMazo(Tarjeta tarjeta) {
        if (tarjeta == null) {
            return;
        }
        listaTarjetas.add(tarjeta);
        ultimaTarjeta = tarjeta;
        cantidadTarjetas = listaTarjetas.size();
    }

    /**
     * La tarjeta que se cantó más recientemente, o null si aún no se canta
     * ninguna.
     */
    public Tarjeta getUltimaTarjeta() {
        return listaTarjetas.isEmpty() ? null : listaTarjetas.get(listaTarjetas.size() - 1);
    }

    public int getCantidadTarjetas() {
        return listaTarjetas.size();
    }

    public List<Tarjeta> getListaTarjetas() {
        return Collections.unmodifiableList(listaTarjetas);
    }
}
