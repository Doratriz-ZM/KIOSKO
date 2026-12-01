package vista.dialogos;

import java.awt.*;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import kiosko.vista.componentes.*;
import kiosko.vista.datos.DatosDemo;
import kiosko.vista.marco.Navegador;
import kiosko.vista.tema.*;

public class NotaCreditoDialogo extends ModalBase {

    private final Object[][] lineas = {{"Refresco Cola 20oz", 24, 4, 75.0}, {"Papitas 45g", 12, 0, 35.0}, {"Galletas soda", 10, 2, 40.0}};
    private final JLabel total = Ui.texto("", Tipografia.bold(20f), Paleta.CARBON);
    private final JLabel unidades = Ui.ayuda("");
    private final JPanel lista = Ui.transparente(new MigLayout("insets 0, gap 8, wrap 1, fillx", "[grow,fill]"));

    public NotaCreditoDialogo(String encf, String cliente) {
        super("Emitir nota de crédito", "e-CF 34 sobre la factura " + encf + " · " + cliente, 600);
        cuerpo.add(seccion("Productos a acreditar"), "wrap, gapbottom 8");
        cuerpo.add(lista, "growx, wrap, gapbottom 16");
        refrescar();
        cuerpo.add(Campo.texto("Motivo", "Devolución: producto vencido", "Describe la razón").requerido().enfocado(), "growx, wrap, gapbottom 14");
        cuerpo.add(Campo.lista("Tipo de modificación", "3 · Corrige montos", "1 · Anula el comprobante", "2 · Corrige texto", "4 · Reemplazo"), "growx, wrap, gapbottom 16");
        Bloque res = new Bloque(new MigLayout("insets 12 16 12 16, gap 0, fillx", "[grow][]", "[][]"), Paleta.GRIS_CLARO, 10);
        res.add(Ui.texto("Crédito (incluye ITBIS 18 %)", Tipografia.regular(13f), Paleta.TEXTO_SUAVE));
        res.add(total, "spany 2, wrap");
        res.add(unidades);
        cuerpo.add(res, "growx");
        botonCancelar();
        botonPrincipal("Emitir e-CF 34", "ok", () -> { Navegador.cerrar(); Navegador.aviso("Nota de crédito emitida", "E340000000022 · en validación DGII", Navegador.TipoAviso.EXITO); });
    }

    private void refrescar() {
        lista.removeAll();
        double sub = 0; int u = 0;
        for (Object[] l : lineas) {
            int fact = (Integer) l[1], dev = (Integer) l[2]; double p = (Double) l[3];
            sub += dev * p; u += dev;
            boolean on = dev > 0;
            Bloque f = new Bloque(new MigLayout("insets 8 14 8 14, gap 0, fillx", "[]12[grow][]16[90!]", "[][]"), on ? Paleta.GRIS_CLARO : Color.WHITE, 8);
            if (!on) f.borde(Paleta.LINEA);
            JCheckBox ch = new JCheckBox(); ch.setSelected(on); ch.setOpaque(false);
            ch.addActionListener(e -> { l[2] = ch.isSelected() ? 1 : 0; refrescar(); });
            f.add(ch, "spany 2");
            f.add(Ui.texto((String) l[0], Tipografia.semibold(14f), Paleta.CARBON));
            f.add(paso(l), "spany 2");
            JLabel imp = Ui.texto(DatosDemo.rd(dev * p), Tipografia.semibold(14f), Paleta.CARBON); imp.setHorizontalAlignment(SwingConstants.RIGHT);
            f.add(imp, "spany 2, growx, wrap");
            f.add(Ui.ayuda("Facturado: " + fact + " × " + DatosDemo.rd(p)));
            lista.add(f);
        }
        double t = sub * 1.18;
        total.setText("− " + DatosDemo.rd(t));
        unidades.setText(u + (u == 1 ? " unidad" : " unidades"));
        lista.revalidate(); lista.repaint();
    }

    private JComponent paso(Object[] l) {
        Bloque b = new Bloque(new MigLayout("insets 2 4 2 4, gap 0", "[]6[26!]6[]"), Color.WHITE, 6).borde(Paleta.LINEA);
        JButton m = new JButton(Iconos.de("menos", 16, Paleta.TEXTO_SUAVE)), p = new JButton(Iconos.de("mas", 16, Paleta.AZUL_ACERO));
        for (JButton x : new JButton[]{m, p}) { x.putClientProperty("JButton.buttonType", "toolBarButton"); x.setMargin(new Insets(2, 2, 2, 2)); }
        m.addActionListener(e -> { l[2] = Math.max(0, (Integer) l[2] - 1); refrescar(); });
        p.addActionListener(e -> { l[2] = Math.min((Integer) l[1], (Integer) l[2] + 1); refrescar(); });
        JLabel n = Ui.texto(String.valueOf(l[2]), Tipografia.semibold(13f), Paleta.CARBON); n.setHorizontalAlignment(SwingConstants.CENTER);
        b.add(m); b.add(n, "growx"); b.add(p);
        return b;
    }
}
