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
import java.util.concurrent.CopyOnWriteArrayList;

/**
 *
 * @author Dayanara Peralta G
 */
public class Control implements IObserverDominio{
    
    private List<FuenteConocimiento> fuentesConocimiento;
    private List<IFuenteNotificable> notificables;
    private DominioDTO dominioActual;

    public Control() {
        this.fuentesConocimiento = new CopyOnWriteArrayList<>();
        this.notificables = new CopyOnWriteArrayList<>();
    }

    public Control(List<FuenteConocimiento> fuentesConocimiento, List<IFuenteNotificable> notificables) {
        this.fuentesConocimiento = asegurarListaSegura(fuentesConocimiento);
        this.notificables = asegurarListaSegura(notificables);
    }

    private static <T> List<T> asegurarListaSegura(List<T> lista) {
        if (lista == null) {
            return new CopyOnWriteArrayList<>();
        }
        return (lista instanceof CopyOnWriteArrayList<T>) ? lista : new CopyOnWriteArrayList<>(lista);
    }
    
    @Override
    public void alCambiarEstado(DominioDTO dominio) {
        this.dominioActual = dominio;
        for(IFuenteNotificable notificable : notificables){
            notificable.notificarCambio(dominio);
        }
        if(evaluarBlackboard()){
            for(FuenteConocimiento fuente : fuentesConocimiento){
                fuente.detener();
            }
        }
    }

    public void suscribirFuente(FuenteConocimiento f) {
        if (f != null && !fuentesConocimiento.contains(f)) {
            fuentesConocimiento.add(f);
        }
    }

    public void suscribirNotificable(IFuenteNotificable n) {
        if (n != null && !notificables.contains(n)) {
            notificables.add(n);
        }
    }
    
    private boolean evaluarBlackboard(){
        return dominioActual != null && dominioActual.isPartidaTerminada();
    }
    
}
