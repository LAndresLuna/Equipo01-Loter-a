/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package receptor;

import cola.IObserverCola;

/**
 *
 * @author maria
 */
public interface IReceptorExterno extends IObserverCola{
    
    public void iniciar();
    
    public void detener();
    
    @Override
    public void update(byte[] mensaje); 
}
