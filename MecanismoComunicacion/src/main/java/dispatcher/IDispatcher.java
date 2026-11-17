/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package dispatcher;

/**
 *
 * @author maria
 */
public interface IDispatcher {
    
    public void enviar(byte[] info, String ip, int puerto);
}
