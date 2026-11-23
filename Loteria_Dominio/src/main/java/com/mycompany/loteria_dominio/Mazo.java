package com.mycompany.loteria_dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;


/**
 * Las tarjetas que todavía no se han cantado.
 *
 * @author nafbr
 */
public class Mazo {

    private final List<Tarjeta> listaTarjetas;
    private final Random random = new Random();

    public Mazo(List<Tarjeta> tarjetas) {
        this.listaTarjetas = new ArrayList<>(tarjetas);
    }

    public void barajar() {
        Collections.shuffle(listaTarjetas, random);
    }

    public boolean estaVacio() {
        return listaTarjetas.isEmpty();
    }

    public int getCantidadTarjetas() {
        return listaTarjetas.size();
    }

    /**
     * Una tarjeta al azar (sin quitarla), o null si el mazo está vacío.
     */
    public Tarjeta getTarjetaRandom() {
        if (estaVacio()) {
            return null;
        }
        return listaTarjetas.get(random.nextInt(listaTarjetas.size()));
    }

    public void removeTarjeta(Tarjeta tarjeta) {
        listaTarjetas.remove(tarjeta);
    }
}
