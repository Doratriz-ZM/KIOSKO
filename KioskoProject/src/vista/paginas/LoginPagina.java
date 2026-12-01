package vista.paginas;

import java.awt.*;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import vista.componentes.*;
import vista.marco.Navegador;
import vista.tema.*;


public class LoginPagina extends JPanel {

    public LoginPagina() {
        super(new MigLayout("insets 0, gap 0, fill", "[50%,fill][50%,fill]", "[fill]"));
        setBackground(Paleta.AZUL_MARINO);

        JPanel marca = new JPanel(new MigLayout("insets 64 64 64 64, gap 0, wrap 1, fillx", "[grow]", "[]push[][]24[]push"));
        marca.setBackground(Paleta.AZUL_PETROLEO);
        marca.add(Graficos.logo(44, true, Color.WHITE));
        marca.add(Ui.parrafo("Vende, factura y valida tus e-CF en un solo lugar.", Tipografia.semibold(38f), Color.WHITE, 560));
        marca.add(Ui.parrafo("Punto de venta para colmados y kioscos con facturación electrónica DGII.", Tipografia.regular(16f), Paleta.MENU_TEXTO, 460), "gaptop 20");
        JPanel lista = Ui.transparente(new MigLayout("insets 0, gap 12, wrap 2"));
        String[][] puntos = {{"ok", "Facturas 31 y 32 validadas al instante"}, {"recibo", "Notas de crédito y cierre diario"}, {"grafica", "Reportes de ventas e inventario"}};
        for (String[] p : puntos) {
            lista.add(new JLabel(Iconos.de(p[0], 22, new Color(0x7FC79E))));
            lista.add(Ui.texto(p[1], Tipografia.semibold(15f), Color.WHITE));
        }
        marca.add(lista);
        add(marca);

        JPanel derecha = new JPanel(new MigLayout("insets 0, fill", "[center]", "[center]"));
        derecha.setBackground(Paleta.AZUL_MARINO);
        Tarjeta t = new Tarjeta(new MigLayout("insets 40 40 32 40, gap 0, wrap 1, fillx", "[320!]"), 16, 18, 0.35f, 10);
        t.add(Ui.texto("Iniciar sesión", Tipografia.semibold(26f), Paleta.CARBON));
        t.add(Ui.subtitulo("Accede con tu usuario de caja."), "gaptop 6, gapbottom 24");
        t.add(Campo.texto("Usuario", "", "Tu usuario").icono("usuario"), "growx, gapbottom 16");
        t.add(Campo.clave("Contraseña", "").icono("candado"), "growx, gapbottom 16");
        t.add(Campo.lista("Caja", "Caja 1 · Mostrador", "Caja 2 · Entrada", "Caja 3 · Despacho").icono("efectivo"), "growx, gapbottom 20");
        JPanel fila = Ui.transparente(new MigLayout("insets 0, gap 0, fillx", "[]push[]"));
        JCheckBox rec = new JCheckBox("Recordar usuario", true);
        rec.setFont(Tipografia.regular(14f)); rec.setOpaque(false);
        fila.add(rec);
        JLabel olvido = Ui.enlace("¿Olvidaste tu clave?");
        Ui.alClic(olvido, () -> Navegador.aviso("Solicitud enviada", "Un administrador restablecerá tu clave.", Navegador.TipoAviso.INFO));
        fila.add(olvido);
        t.add(fila, "growx, gapbottom 24");
        Boton entrar = new Boton("Entrar", null, Boton.Tipo.PRIMARIO, 52);
        entrar.addActionListener(e -> Navegador.entrar());
        t.add(entrar, "growx, h 52!");
        t.add(Ui.texto("Versión 1.0 · Ambiente de certificación DGII", Tipografia.regular(12f), Paleta.TEXTO_SUAVE), "alignx center, gaptop 20");
        derecha.add(t);
        add(derecha);

        SwingUtilities.invokeLater(() -> { JRootPane rp = getRootPane(); if (rp != null) rp.setDefaultButton(entrar); });
    }
}
