package com.mycompany.loteria_comun.enums;

/**
 * Las 54 tarjetas de la Lotería. El número de la tarjeta es su posición + 1.
 *
 * @author nafbr
 */
public enum NombreTarjeta {
    EL_GALLO("El gallo"), EL_DIABLITO("El diablito"), LA_DAMA("La dama"), EL_CATRIN("El catrín"),
    EL_PARAGUAS("El paraguas"), LA_SIRENA("La sirena"), LA_ESCALERA("La escalera"), LA_BOTELLA("La botella"),
    EL_BARRIL("El barril"), EL_ARBOL("El árbol"), EL_MELON("El melón"), EL_VALIENTE("El valiente"),
    EL_GORRITO("El gorrito"), LA_MUERTE("La muerte"), LA_PERA("La pera"), LA_BANDERA("La bandera"),
    EL_BANDOLON("El bandolón"), EL_VIOLONCELLO("El violoncello"), LA_GARZA("La garza"), EL_PAJARO("El pájaro"),
    LA_MANO("La mano"), LA_BOTA("La bota"), LA_LUNA("La luna"), EL_COTORRO("El cotorro"),
    EL_BORRACHO("El borracho"), EL_NEGRITO("El negrito"), EL_CORAZON("El corazón"), LA_SANDIA("La sandía"),
    EL_TAMBOR("El tambor"), EL_CAMARON("El camarón"), LAS_JARAS("Las jaras"), EL_MUSICO("El músico"),
    LA_ARANA("La araña"), EL_SOLDADO("El soldado"), LA_ESTRELLA("La estrella"), EL_CAZO("El cazo"),
    EL_MUNDO("El mundo"), EL_APACHE("El apache"), EL_NOPAL("El nopal"), EL_ALACRAN("El alacrán"),
    LA_ROSA("La rosa"), LA_CALAVERA("La calavera"), LA_CAMPANA("La campana"), EL_CANTARITO("El cantarito"),
    EL_VENADO("El venado"), EL_SOL("El sol"), LA_CORONA("La corona"), LA_CHALUPA("La chalupa"),
    EL_PINO("El pino"), EL_PESCADO("El pescado"), LA_PALMA("La palma"), LA_MACETA("La maceta"),
    EL_ARPA("El arpa"), LA_RANA("La rana");

    private final String etiqueta;

    NombreTarjeta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public int getNumero() {
        return ordinal() + 1;
    }
}
