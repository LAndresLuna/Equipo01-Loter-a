/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dtos;

import com.mycompany.loteria_comun.enums.NombreTarjeta;
import java.io.Serializable;

/**
 *
 * @author maria
 */
public class CasillaDTO implements Serializable {

    private static final long serialVersionUID = 1L;
    
    private Long id;
    private Integer numero;
    private NombreTarjeta nombre;
    private String imagen;
    private boolean marcada;
    private int fila;
    private int columna;
    
    public CasillaDTO(){}

    public Long getId(){ return id; }
    
    public void setId(Long id){ this.id = id; }
    
    public Integer getNumero() { return numero; }

    public void setNumero(Integer numero) { this.numero = numero; }

    public NombreTarjeta getNombre() { return nombre; }

    public void setNombre(NombreTarjeta nombre) {
        this.nombre = nombre;
    }

    public String getImagen() { return imagen; }

    public void setImagen(String imagen) { this.imagen = imagen; }

    public boolean isMarcada() { return marcada; }

    public void setMarcada(boolean marcada) { this.marcada = marcada; }

    public int getFila() { return fila; }

    public void setFila(int fila) { this.fila = fila; }

    public int getColumna() { return columna; }

    public void setColumna(int columna) { this.columna = columna; }
}
