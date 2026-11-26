package com.mycompany.loteria_dominio;

import dtos.DominioDTO;

/**
 * 
 * @author maria
 */

public interface IObserverDominio {
    
    public void alCambiarEstado(DominioDTO dominio);
}
