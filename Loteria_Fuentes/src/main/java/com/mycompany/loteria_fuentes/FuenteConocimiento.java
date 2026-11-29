/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.loteria_fuentes;

import com.mycompany.loteria_dominio.IDominio;

/**
 *
 * @author maria
 */
public abstract class FuenteConocimiento {
    
    protected IDominio dominio;
    
    public FuenteConocimiento(IDominio dominio){
        this.dominio = dominio;
    }
    
    protected abstract void ejecutar();
    
    public void detener(){}
}
