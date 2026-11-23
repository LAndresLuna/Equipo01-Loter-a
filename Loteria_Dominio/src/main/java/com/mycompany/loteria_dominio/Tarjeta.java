package com.mycompany.loteria_dominio;

import com.mycompany.loteria_comun.enums.NombreTarjeta;
import java.util.Objects;

/** Una tarjeta del mazo (la que "canta" el gritón). Inmutable. */
public class Tarjeta {
    private final int numero;
    private final NombreTarjeta nombre;
    private final String imagen;

    public Tarjeta(NombreTarjeta nombre) {
        this.nombre = Objects.requireNonNull(nombre);
        this.numero = nombre.getNumero();
        this.imagen = String.format("img/tarjetas/%02d.png", numero); // ajusta a tu carpeta de recursos
    }

    public int getNumero() { return numero; }
    public NombreTarjeta getNombre() { return nombre; }
    public String getImagen() { return imagen; }

    @Override public boolean equals(Object o) {
        return o instanceof Tarjeta t && t.numero == numero;
    }
    @Override public int hashCode() { return Integer.hashCode(numero); }
    @Override public String toString() { return nombre.getEtiqueta(); }
}
