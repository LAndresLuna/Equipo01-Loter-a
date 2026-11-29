/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.loteria_control;

import com.mycompany.loteria_dominio.IObserverDominio;
import dtos.DominioDTO;
import java.util.List;

/**
 *
 * @author Dayanara Peralta G
 */
public class Control implements IObserverDominio{
    
    private List<FuenteConocimiento> fuentesConocimiento;
    private List<IFuenteNotificable> notificables;

    @Override
    public void alCambiarEstado(DominioDTO dominio) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
    
}
