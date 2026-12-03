package vista.componentes;

import java.awt.Color;
import java.sql.SQLException;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import repository.ConexionBD;
import vista.tema.Paleta;
import vista.tema.Tipografia;


public final class EstadoVacio {
    private EstadoVacio() {}

    public static JPanel crear(String icono, String titulo, String detalle, Color fondoIcono, Color colorIcono, JComponent accion) {
        JPanel p = Ui.transparente(new MigLayout("insets 32 20 32 20, gap 0, wrap 1, align center center", "[center]"));
        p.add(Graficos.iconoEnRecuadro(icono, 56, 26, fondoIcono, colorIcono, 28));
        p.add(Ui.texto(titulo, Tipografia.semibold(15f), Paleta.CARBON), "gaptop 14");
        if (detalle != null) p.add(Ui.parrafo("<center>" + detalle + "</center>", Tipografia.regular(13f), Paleta.TEXTO_SUAVE, 420), "gaptop 6");
        if (accion != null) p.add(accion, "gaptop 16");
        return p;
    }

    public static JPanel vacio(String icono, String titulo, String detalle) {
        return crear(icono, titulo, detalle, Paleta.GRIS_CLARO, Paleta.TEXTO_TENUE, null);
    }


    public static JPanel errorBD(SQLException e, Runnable reintentar) {
        Boton b = null;
        if (reintentar != null) {
            b = new Boton("Reintentar", "refrescar", Boton.Tipo.SECUNDARIO);
            b.addActionListener(ev -> reintentar.run());
        }
        String msg = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
        if (msg.length() > 220) msg = msg.substring(0, 220) + "…";
        return crear("alerta", "No se pudo leer la base de datos",
            esc(msg) + "<br><br><b>" + esc(ConexionBD.descripcion()) + "</b>" + pista(e), Paleta.ERR_FONDO, Paleta.ERR_TEXTO, b);
    }
    private static String pista(SQLException e) {
        String m = String.valueOf(e.getMessage()).toLowerCase();
        if (m.contains("integrated authentication") || m.contains("mssql-jdbc_auth"))
            return "<br><br>Falta <b>mssql-jdbc_auth-13.6.0.x64.dll</b>: cópiala en lib y agrega -Djava.library.path=lib al ejecutar.";
        if (m.contains("tcp/ip") || m.contains("connect timed out") || m.contains("browser"))
            return "<br><br>Revisa que SQL Server (SQLEXPRESS) esté iniciado, que TCP/IP esté habilitado y que el servicio SQL Server Browser esté en ejecución.";
        if (m.contains("login failed") || m.contains("cannot open database"))
            return "<br><br>Revisa el nombre de la base en kiosko.properties y que tu usuario de Windows tenga acceso a ella.";
        if (m.contains("no suitable driver"))
            return "<br><br>Falta el driver mssql-jdbc en el build path (carpeta lib).";
        return "";
    }

    private static String esc(String s) { return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;"); }
}
