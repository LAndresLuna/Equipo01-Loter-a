/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dtos;

import java.io.Serializable;
import java.util.List;

/**
 *
 * @author maria
 */
public class CartaDTO implements Serializable {

    private static final long serialVersionUID = 1L;
    
    private Integer numeroTablero;
    private String imgTablero;
    private List<CasillaDTO> casillas;
    
    public CartaDTO(){}

    public CartaDTO(Integer numeroTablero, String imgTablero, List<CasillaDTO> casillas) {
        this.numeroTablero = numeroTablero;
        this.imgTablero = imgTablero;
        this.casillas = casillas;
    }

    public Integer getNumeroTablero() { return numeroTablero; }

    public void setNumeroTablero(Integer numeroTablero) { this.numeroTablero = numeroTablero; }

    public String getImgTablero() { return imgTablero; }

    public void setImgTablero(String imgTablero) { this.imgTablero = imgTablero; }

    public List<CasillaDTO> getCasillas() { return casillas; }
}
