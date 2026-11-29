/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.loteria_control;

import com.mycompany.loteria_dominio.IObserverDominio;
import com.mycompany.loteria_fuentes.FuenteConocimiento;
import com.mycompany.loteria_fuentes.IFuenteNotificable;
import dtos.DominioDTO;
import java.util.List;

/**
 *
 * @author Dayanara Peralta G
 */
public class Control implements IObserverDominio{
    
    private List<FuenteConocimiento> fuentesConocimiento;
    private List<IFuenteNotificable> notificables;
    private DominioDTO dominioActual;

    public Control(List<FuenteConocimiento> fuentesConocimiento, List<IFuenteNotificable> notificables, DominioDTO dominioActual) {
        this.fuentesConocimiento = fuentesConocimiento;
        this.notificables = notificables;
        this.dominioActual = dominioActual;
    }
    
    @Override
    public void alCambiarEstado(DominioDTO dominio) {
        for(IFuenteNotificable notificable : notificables){
            notificable.notificarCambio(dominio);
        }
        if(evaluarBlackboard()){
            for(FuenteConocimiento fuente : fuentesConocimiento){
                fuente.detener();
            }
        }
    }
    
    private boolean evaluarBlackboard(){
        return !dominioActual.isPartidaTerminada();
    }
    
}
