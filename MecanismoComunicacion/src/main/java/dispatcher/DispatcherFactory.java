/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dispatcher;

/**
 *
 * @author maria
 */
public class DispatcherFactory {
    
    public static IDispatcher crear(String host, int puerto){
        return new Dispatcher(host, puerto);
    }
}
