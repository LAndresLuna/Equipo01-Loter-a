/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.loteria_fuentes;

import com.mycompany.loteria_dominio.IDominio;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 *
 * @author maria
 */
public class Griton extends FuenteConocimiento {
    
    // este es el hilo que triggerea al gritón
    private final ScheduledExecutorService trigger = Executors.newSingleThreadScheduledExecutor();
    private final long segundos;
    // esta tarea sirve para establecer que cada 5 segs debe ejecutar un método del gritón
    private ScheduledFuture<?> tarea;
    
    public Griton(IDominio dominio, long segundos){
        super(dominio);
        this.segundos = segundos;
    }
    
    /*
    este es el método que mi caso de uso (iniciar partida) debería activar antes de cambiar
    al caso del equipo, aunque para esta entrega nosotros lo haríamos directamente desde el main, im guessing
    */
    public void iniciar(){
        tarea = trigger.scheduleAtFixedRate(this::triggerGriton, segundos, segundos, TimeUnit.SECONDS);
    }
    
    @Override
    public void detener(){
        if(tarea != null){
            tarea.cancel(false);
        }
        trigger.shutdown();
    }
    
    @Override
    protected void ejecutar(){
        dominio.sacarTarjeta();
    }
    
    public void triggerGriton(){
        ejecutar();
    }
}
