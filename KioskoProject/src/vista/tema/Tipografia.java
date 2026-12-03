package vista.tema;

import com.formdev.flatlaf.fonts.inter.FlatInterFont;
import java.awt.Font;


public final class Tipografia {
    private Tipografia() {}

    public static Font regular(float size)  { return new Font(FlatInterFont.FAMILY, Font.PLAIN, 1).deriveFont(size); }
    public static Font semibold(float size) { return new Font(FlatInterFont.FAMILY_SEMIBOLD, Font.PLAIN, 1).deriveFont(size); }
    public static Font bold(float size)     { return new Font(FlatInterFont.FAMILY, Font.BOLD, 1).deriveFont(size); }
    public static Font mono(float size)     { return new Font(Font.MONOSPACED, Font.PLAIN, 1).deriveFont(size); }

    public static Font tituloPantalla() { return semibold(24f); }
    public static Font tituloTarjeta()  { return semibold(18f); }
    public static Font cuerpo()         { return regular(14f); }
    public static Font etiqueta()       { return semibold(13f); }
    public static Font ayuda()          { return regular(12f); }
}
