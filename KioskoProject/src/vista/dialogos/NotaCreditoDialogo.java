package vista.dialogos;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import model.DetalleVenta;
import repository.AlmacenDatos.ComprobanteRegistro;
import vista.componentes.*;
import vista.marco.Navegador;
import vista.tema.*;


public class NotaCreditoDialogo extends ModalBase {


    private static final class Linea { final DetalleVenta d; int devolver; Linea(DetalleVenta d) { this.d = d; } }

    private final List<Linea> lineas = new ArrayList<>();
    private final JLabel total = Ui.texto("", Tipografia.bold(20f), Paleta.CARBON);
    private final JLabel unidades = Ui.ayuda("");
    private final JPanel lista = Ui.transparente(new MigLayout("insets 0, gap 8, wrap 1, fillx", "[grow,fill]"));

    public NotaCreditoDialogo(ComprobanteRegistro factura) {
        super("Emitir nota de crédito", "e-CF 34 sobre la factura " + factura.encf() + " · " + factura.clienteNombre(), 600);
        for (DetalleVenta d : factura.detalles()) lineas.add(new Linea(d));
        cuerpo.add(seccion("Productos a acreditar"), "wrap, gapbottom 8");
        JScrollPane sp = new JScrollPane(lista);
        sp.setBorder(BorderFactory.createEmptyBorder()); sp.setOpaque(false); sp.getViewport().setOpaque(false);
        cuerpo.add(sp, "growx, wrap, gapbottom 16, hmax 220");
        refrescar();
        cuerpo.add(Campo.texto("Motivo", "", "Ej.: devolución por producto vencido").requerido().enfocado(), "growx, wrap, gapbottom 14");
        cuerpo.add(Campo.lista("Tipo de modificación", "3 · Corrige montos", "1 · Anula el comprobante", "2 · Corrige texto", "4 · Reemplazo"), "growx, wrap, gapbottom 16");
        Bloque res = new Bloque(new MigLayout("insets 12 16 12 16, gap 0, fillx", "[grow][]", "[][]"), Paleta.GRIS_CLARO, 10);
        res.add(Ui.texto("Crédito (incluye ITBIS)", Tipografia.regular(13f), Paleta.TEXTO_SUAVE));
        res.add(total, "spany 2, wrap");
        res.add(unidades);
        cuerpo.add(res, "growx");
        botonCancelar();
        botonPrincipal("Emitir e-CF 34", "ok", () -> {
            Navegador.cerrar();
            Navegador.aviso("Pendiente de conectar", "Emitir la nota de crédito corresponde a FacturacionService.", Navegador.TipoAviso.INFO);
        });
    }

    private void refrescar() {
        lista.removeAll();
        double t = 0; int u = 0;
        if (lineas.isEmpty()) lista.add(EstadoVacio.vacio("paquete", "La factura no tiene líneas", null));
        for (Linea l : lineas) {
            double precio = l.d.getProducto().getPrecioVenta(), tasa = l.d.getProducto().getItbis();
            t += l.devolver * precio * (1 + tasa / 100); u += l.devolver;
            boolean on = l.devolver > 0;
            Bloque f = new Bloque(new MigLayout("insets 8 14 8 14, gap 0, fillx", "[]12[grow][]16[100!]", "[][]"), on ? Paleta.GRIS_CLARO : Color.WHITE, 8);
            if (!on) f.borde(Paleta.LINEA);
            JCheckBox ch = new JCheckBox(); ch.setSelected(on); ch.setOpaque(false);
            ch.addActionListener(e -> { l.devolver = ch.isSelected() ? 1 : 0; refrescar(); });
            f.add(ch, "spany 2");
            f.add(Ui.texto(l.d.getProducto().getNombre(), Tipografia.semibold(14f), Paleta.CARBON), "wmin 0");
            f.add(paso(l), "spany 2");
            JLabel imp = Ui.texto(Formato.rd(l.devolver * precio), Tipografia.semibold(14f), Paleta.CARBON); imp.setHorizontalAlignment(SwingConstants.RIGHT);
            f.add(imp, "spany 2, growx, wrap");
            f.add(Ui.ayuda("Facturado: " + l.d.getCantidad() + " × " + Formato.rd(precio) + (tasa == 0 ? " · Exento" : " · ITBIS " + Math.round(tasa) + "%")));
            lista.add(f);
        }
        total.setText("− " + Formato.rd(Math.round(t * 100) / 100.0));
        unidades.setText(u + (u == 1 ? " unidad" : " unidades"));
        lista.revalidate(); lista.repaint();
    }

    private JComponent paso(Linea l) {
        Bloque b = new Bloque(new MigLayout("insets 2 4 2 4, gap 0", "[]6[26!]6[]"), Color.WHITE, 6).borde(Paleta.LINEA);
        JButton m = new JButton(Iconos.de("menos", 16, Paleta.TEXTO_SUAVE)), p = new JButton(Iconos.de("mas", 16, Paleta.AZUL_ACERO));
        for (JButton x : new JButton[]{m, p}) { x.putClientProperty("JButton.buttonType", "toolBarButton"); x.setMargin(new Insets(2, 2, 2, 2)); }
        m.addActionListener(e -> { l.devolver = Math.max(0, l.devolver - 1); refrescar(); });
        p.addActionListener(e -> { l.devolver = Math.min(l.d.getCantidad(), l.devolver + 1); refrescar(); });
        JLabel n = Ui.texto(String.valueOf(l.devolver), Tipografia.semibold(13f), Paleta.CARBON); n.setHorizontalAlignment(SwingConstants.CENTER);
        b.add(m); b.add(n, "growx"); b.add(p);
        return b;
    }
}
