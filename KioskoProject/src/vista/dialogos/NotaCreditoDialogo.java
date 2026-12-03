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
import Service.Servicios;
import model.FacturaElectronica;
import model.NotaCredito;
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
        Campo motivo = Campo.texto("Motivo", "", "Ej.: devolución por producto vencido").requerido().enfocado();
        cuerpo.add(motivo, "growx, wrap, gapbottom 14");
        Campo tipoMod = Campo.lista("Tipo de modificación", "3 · Corrige montos", "1 · Anula el comprobante", "2 · Corrige texto");
        ((JComboBox<?>) tipoMod.control()).addActionListener(e -> {
            if (ModalBase.indice(tipoMod) == 1) { for (Linea l : lineas) l.devolver = l.d.getCantidad(); refrescar(); }
        });
        cuerpo.add(tipoMod, "growx, wrap, gapbottom 16");
        Bloque res = new Bloque(new MigLayout("insets 12 16 12 16, gap 0, fillx", "[grow][]", "[][]"), Paleta.GRIS_CLARO, 10);
        res.add(Ui.texto("Crédito (incluye ITBIS)", Tipografia.regular(13f), Paleta.TEXTO_SUAVE));
        res.add(total, "spany 2, wrap");
        res.add(unidades);
        cuerpo.add(res, "growx");
        botonCancelar();
        botonPrincipal("Emitir e-CF 34", "ok", () -> {
            NotaCredito[] nc = {null};
            boolean ok = ModalBase.intentar("No se pudo emitir la nota de crédito", () -> {
                if (!(factura.comprobante() instanceof FacturaElectronica original)) throw new IllegalStateException("El comprobante no es una factura.");
                if (ModalBase.texto(motivo).isEmpty()) throw new IllegalArgumentException("Escribe el motivo de la nota de crédito.");


                FacturaElectronica acreditar = new FacturaElectronica(original.getEncf(), original.getFechaEmision(), original.getCliente(), original.getTipoEcf());
                acreditar.setId(original.getId());
                acreditar.setEstado(original.getEstado());
                for (Linea l : lineas) if (l.devolver > 0) acreditar.agregarDetalle(new DetalleVenta(l.d.getProducto(), l.devolver));
                if (acreditar.getDetalles().isEmpty()) throw new IllegalArgumentException("Elige al menos un producto a acreditar.");
                String codigo = ((String) ((JComboBox<?>) tipoMod.control()).getSelectedItem()).substring(0, 1);
                nc[0] = Servicios.facturacion().emitirNotaCredito(acreditar, ModalBase.texto(motivo) + " (código " + codigo + ")");
                Servicios.cajas.registrar(nc[0]);
                Servicios.envioDGII().enviar(nc[0]);
                Servicios.envioDGII().resolver(nc[0]);
            });
            if (ok) {
                Navegador.recargar();
                Navegador.aviso("Nota de crédito emitida", nc[0].getEncf() + " · − " + Formato.rd(nc[0].getTotal()) + " · " + nc[0].getEstado().getEtiqueta(), Navegador.TipoAviso.EXITO);
            }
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
