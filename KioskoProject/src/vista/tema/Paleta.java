package vista.tema;

import java.awt.Color;


public final class Paleta {
    private Paleta() {}

   
    public static final Color AZUL_MARINO   = new Color(0x0F1D2B); 
    public static final Color AZUL_ACERO    = new Color(0x2F5D8A); 
    public static final Color AZUL_PETROLEO = new Color(0x1B364D); 
    public static final Color VERDE         = new Color(0x2D8A56); 
    public static final Color GRIS_CLARO    = new Color(0xF4F6F8); 
    public static final Color BLANCO        = new Color(0xFFFFFF); 
    public static final Color CARBON        = new Color(0x222222); 


    public static final Color LINEA         = new Color(0xDDE3E9);
    public static final Color TEXTO_SUAVE   = new Color(0x5E6E7E);
    public static final Color TEXTO_TENUE   = new Color(0x8A97A4);
    public static final Color MENU_TEXTO    = new Color(0xB7C6D6);
    public static final Color MENU_DIVISOR  = new Color(0x22364B);
    public static final Color ENCAB_ACTIVO  = new Color(0x24425E);
    public static final Color PISTA         = new Color(0xF2F5F8);
    public static final Color BARRA_SUAVE   = new Color(0xBCCDE0);


    public static final Color ACERO_SUAVE   = new Color(0xE8EFF7);
    public static final Color VERDE_SUAVE   = new Color(0xE9F5EE);
    public static final Color FILA_NO_LEIDA = new Color(0xF6F9FC);


    public static final Color OK_FONDO = new Color(0xE9F5EE), OK_BORDE = new Color(0xBFE0CC), OK_TEXTO = new Color(0x1F6B42);
    public static final Color PROC_FONDO = new Color(0xE8EFF7), PROC_BORDE = new Color(0xC3D4E8), PROC_TEXTO = new Color(0x2F5D8A);
    public static final Color ERR_FONDO = new Color(0xFBECEC), ERR_BORDE = new Color(0xEBC4C4), ERR_TEXTO = new Color(0x9E2F2F);
    public static final Color COND_FONDO = new Color(0xFFF6E3), COND_BORDE = new Color(0xF0D9A6), COND_TEXTO = new Color(0x7A5200);

    public static Color alfa(Color c, float a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.round(a * 255));
    }
}
