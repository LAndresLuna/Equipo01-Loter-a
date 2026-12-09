/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package serializadora;

import com.mycompany.loteria_comun.enums.TipoMensaje;

/**
 * Contrato de deserialización parcial para inspección ligera de encabezados en enrutamiento.
 *
 * @author maria
 */
public interface IDeserializadoraParcial {

    Long extraerJugador(byte[] mensaje);

    TipoMensaje extraerTipo(byte[] mensaje);
}
