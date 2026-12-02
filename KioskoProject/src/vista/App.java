package vista;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.fonts.inter.FlatInterFont;
import java.util.HashMap;
import java.util.Map;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import vista.marco.VentanaPrincipal;


public final class App {

    public static void main(String[] args) {
        System.setProperty("flatlaf.uiScale.allowScaleDown", "true");
        instalarTema();
        String pagina = null;
        for (String a : args) if (a.startsWith("--pagina=")) pagina = a.substring(9);
        final String p = pagina;
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal v = new VentanaPrincipal();
            if (p != null) v.abrir(p);
            v.setVisible(true);
        });
    }

  
    public static void instalarTema() {
        FlatInterFont.install();
        FlatLaf.setPreferredFontFamily(FlatInterFont.FAMILY);
        FlatLaf.setPreferredLightFontFamily(FlatInterFont.FAMILY_LIGHT);
        FlatLaf.setPreferredSemiboldFontFamily(FlatInterFont.FAMILY_SEMIBOLD);

        Map<String, String> d = new HashMap<>();
        d.put("@accentColor", "#2F5D8A");
        d.put("@background", "#F4F6F8");
        d.put("@foreground", "#222222");
        d.put("Component.arc", "8");
        d.put("TextComponent.selectAllOnFocusPolicy", "never");
        d.put("TextComponent.arc", "8");
        d.put("Button.arc", "8");
        d.put("Component.focusWidth", "0");
        d.put("Component.innerFocusWidth", "1");
        d.put("Component.borderColor", "#DDE3E9");
        d.put("Component.focusedBorderColor", "#2F5D8A");
        d.put("TextField.placeholderForeground", "#8A97A4");
        d.put("TextField.background", "#FFFFFF");
        d.put("PasswordField.background", "#FFFFFF");
        d.put("ComboBox.background", "#FFFFFF");
        d.put("ScrollBar.thumbArc", "999");
        d.put("ScrollBar.thumbInsets", "2,2,2,2");
        d.put("ScrollBar.width", "10");
        d.put("ScrollBar.showButtons", "false");
        d.put("ScrollBar.track", "#F4F6F8");
        d.put("Table.selectionBackground", "#E8EFF7");
        d.put("Table.selectionForeground", "#222222");
        d.put("CheckBox.icon.selectedBackground", "#2D8A56");
        d.put("CheckBox.icon.selectedBorderColor", "#2D8A56");
        d.put("CheckBox.icon.checkmarkColor", "#FFFFFF");
        d.put("CheckBox.arc", "4");
        d.put("ToolTip.background", "#0F1D2B");
        d.put("ToolTip.foreground", "#FFFFFF");
        d.put("TitlePane.background", "#0F1D2B");
        d.put("TitlePane.foreground", "#FFFFFF");
        d.put("TitlePane.inactiveBackground", "#0F1D2B");
        d.put("TitlePane.inactiveForeground", "#9FB3C8");
        d.put("TitlePane.buttonHoverBackground", "#1F3A52");
        d.put("TitlePane.buttonPressedBackground", "#2E5270");
        d.put("TitlePane.closeHoverBackground", "#C42B1C");
        d.put("TitlePane.closeHoverForeground", "#FFFFFF");
        d.put("TitlePane.unifiedBackground", "false");
        d.put("TitlePane.embeddedForeground", "#FFFFFF");
        FlatLaf.setGlobalExtraDefaults(d);
        FlatLightLaf.setup();
        
        net.miginfocom.layout.PlatformDefaults.setHorizontalScaleFactor(1f);
        net.miginfocom.layout.PlatformDefaults.setVerticalScaleFactor(1f);
        UIManager.put("defaultFont", UIManager.getFont("defaultFont").deriveFont(14f));
    }
}
