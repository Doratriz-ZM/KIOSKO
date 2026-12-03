package vista.dialogos;

import java.awt.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import net.miginfocom.swing.MigLayout;
import vista.componentes.*;
import repository.AlmacenDatos;
import repository.AlmacenDatos.ClienteRegistro;
import java.util.List;
import model.Cliente;
import model.DetalleVenta;
import model.FacturaElectronica;
import Service.Servicios;
import vista.marco.Navegador;
import vista.tema.*;


public class ConfirmarFacturaDialogo extends ModalBase {

    private final double totalCobrar;
    private final JLabel cambio = Ui.texto("", Tipografia.bold(18f), Paleta.OK_TEXTO);
    private final Bloque bloqueCambio = new Bloque(new MigLayout("insets 0 14 0 14, gap 0, fill", "[grow][]", "[44!]"), Paleta.OK_FONDO, 8);
    private int tipo = 0; 

    private ClienteRegistro cliente;
    private final JLabel lblCliente = Ui.texto("", Tipografia.semibold(15f), Paleta.CARBON);
    private final JLabel lblRnc = Ui.ayuda("");
    private final JLabel nota = Ui.ayuda("");
    private String encf32, encf31;
    private OpcionTarjeta t31, t32;

    private final List<DetalleVenta> lineas;

    public ConfirmarFacturaDialogo(ClienteRegistro clienteInicial, List<DetalleVenta> lineas, double subtotal, double itbis, Runnable alEmitir) {
        super("Confirmar factura", "Revisa el cliente, el tipo de comprobante y el pago antes de emitir el e-CF.", 640);
        totalCobrar = subtotal + itbis;
        this.lineas = lineas;
        int unidades = lineas.stream().mapToInt(DetalleVenta::getCantidad).sum();
        cliente = clienteInicial;
        try {
            AlmacenDatos d = new AlmacenDatos();
            encf32 = d.proximoEncf("32"); encf31 = d.proximoEncf("31");
        } catch (java.sql.SQLException e) { encf32 = encf31 = null; }

        cuerpo.add(seccion("Cliente"), "wrap, gapbottom 8");
        Bloque cli = new Bloque(new MigLayout("insets 10 14 10 14, gap 0, fillx", "[]12[grow][]", "[][]"), Color.WHITE, 8).borde(Paleta.LINEA);
        cli.add(new JLabel(Iconos.de("usuario", 22, Paleta.AZUL_ACERO)), "spany 2");
        cli.add(lblCliente);
        JLabel cambiar = Ui.enlace("Cambiar");
        cli.add(cambiar, "spany 2, wrap");
        cli.add(lblRnc);
        cuerpo.add(cli, "growx, wrap, gapbottom 18");

        cuerpo.add(seccion("Tipo de comprobante"), "wrap, gapbottom 8");
        JPanel tipos = Ui.transparente(new MigLayout("insets 0, gap 12, fillx", "[grow,fill][grow,fill]"));
        t32 = new OpcionTarjeta("e-CF 32 · Consumo", "Para consumidor final", true);
        t31 = new OpcionTarjeta("e-CF 31 · Crédito fiscal", "Requiere RNC del cliente", false);
        Ui.alClic(t32, () -> elegirTipo(0));
        Ui.alClic(t31, () -> {
            if (cliente == null || !cliente.tieneRnc()) { Navegador.aviso("El e-CF 31 requiere RNC", "Elige un cliente con RNC.", Navegador.TipoAviso.ERROR); return; }
            elegirTipo(1);
        });
        Ui.alClic(cambiar, () -> Dialogos.seleccionarClienteEn(c -> { cliente = c; mostrarCliente(); }, this));
        tipos.add(t32, "h 64!"); tipos.add(t31, "h 64!");
        cuerpo.add(tipos, "growx, wrap, gapbottom 18");

        cuerpo.add(seccion("Método de pago"), "wrap, gapbottom 8");
        JPanel pagos = Ui.transparente(new MigLayout("insets 0, gap 12, fillx", "[grow,fill][grow,fill][grow,fill]"));
        String[][] m = {{"Efectivo", "efectivo"}, {"Tarjeta", "tarjeta"}, {"Transferencia", "banco"}};
        ButtonGroup bg = new ButtonGroup();
        JToggleButton[] bs = new JToggleButton[3];
        for (int i = 0; i < 3; i++) {
            JToggleButton b = new BotonPago(m[i][0], m[i][1]);
            bs[i] = b; bg.add(b); pagos.add(b, "h 52!");
            final int idx = i;
            b.addActionListener(e -> bloqueCambio.setVisible(idx == 0));
        }
        bs[0].setSelected(true);
        cuerpo.add(pagos, "growx, wrap, gapbottom 18");

        JPanel monto = Ui.transparente(new MigLayout("insets 0, gap 16, fillx", "[grow,fill][grow,fill]", "[][]"));
        Campo recibido = Campo.texto("Monto recibido", "500.00", null).prefijo("RD$").soloNumeros(9, true).enfocado();
        monto.add(recibido, "spany 2");
        monto.add(Ui.texto("Devolver al cliente", Tipografia.semibold(13f), Paleta.TEXTO_SUAVE), "wrap, gapbottom 6");
        bloqueCambio.add(Ui.texto("Cambio", Tipografia.semibold(14f), Paleta.OK_TEXTO));
        bloqueCambio.add(cambio);
        monto.add(bloqueCambio, "growx");
        cuerpo.add(monto, "growx, wrap, gapbottom 18");
        recibido.campoTexto().getDocument().addDocumentListener(new DocumentListener() {
            void act() { calcular(recibido.campoTexto().getText()); }
            public void insertUpdate(DocumentEvent e) { act(); } public void removeUpdate(DocumentEvent e) { act(); } public void changedUpdate(DocumentEvent e) { act(); }
        });
        calcular("500.00");

        Bloque res = new Bloque(new MigLayout("insets 14 16 14 16, gap 6, wrap 2, fillx", "[grow][]"), Paleta.GRIS_CLARO, 10);
        res.add(Ui.texto("Subtotal (" + unidades + (unidades == 1 ? " artículo)" : " artículos)"), Tipografia.regular(14f), Paleta.TEXTO_SUAVE));
        res.add(Ui.texto(Formato.rd(subtotal), Tipografia.semibold(14f), Paleta.CARBON), "alignx right");
        res.add(Ui.texto("ITBIS", Tipografia.regular(14f), Paleta.TEXTO_SUAVE));
        res.add(Ui.texto(Formato.rd(itbis), Tipografia.semibold(14f), Paleta.CARBON), "alignx right");
        res.add(Ui.texto("Total a cobrar", Tipografia.bold(16f), Paleta.CARBON), "gaptop 4");
        res.add(Ui.texto(Formato.rd(totalCobrar), Tipografia.bold(22f), Paleta.CARBON), "alignx right, gaptop 4");
        cuerpo.add(res, "growx, wrap");
        cuerpo.add(nota, "gaptop 10");
        mostrarCliente();

        pieDer.removeAll();
        Boton cancelar = new Boton("Cancelar", Boton.Tipo.CONTORNO);
        cancelar.addActionListener(e -> Navegador.cerrar());
        Boton emitir = new Boton("Emitir e-CF", "ok", Boton.Tipo.PRIMARIO, 52);
        emitir.addActionListener(e -> {
            double rec = leer(recibido.campoTexto().getText());
            boolean efectivo = bs[0].isSelected();
            if (efectivo && rec + 0.004 < totalCobrar) { Navegador.aviso("Monto recibido insuficiente", "Faltan " + Formato.rd(totalCobrar - rec) + ".", Navegador.TipoAviso.ERROR); return; }
            Cliente cl = cliente == null ? new Cliente(null, "Consumidor final", null, "32", null, null, null) : cliente.cliente();
            String tipoEcf = tipo == 0 ? "32" : "31";
            FacturaElectronica[] f = {null};
            emitir.setEnabled(false);
            boolean ok = ModalBase.intentar("No se pudo emitir la factura", () -> {
                f[0] = Servicios.facturacion().emitirFactura(cl, lineas, tipoEcf);
                Servicios.cajas.registrar(f[0]);
               
                Servicios.envioDGII().enviar(f[0]);
                Servicios.envioDGII().resolver(f[0]);
            });
            emitir.setEnabled(true);
            if (!ok) return;
            Navegador.cerrar();
            alEmitir.run();
            Dialogos.facturaEmitida(f[0], efectivo ? Math.max(0, rec - totalCobrar) : 0);
        });
        pieDer.setLayout(new MigLayout("insets 0, gap 12"));
        pieDer.add(cancelar, "w 120:280:280, h 52!");
        pieDer.add(emitir, "w 160:280:280, h 52!");
    }

    private void elegirTipo(int t) {
        tipo = t; t32.setSel(t == 0); t31.setSel(t == 1);
        String e = t == 0 ? encf32 : encf31;
        nota.setText(e == null ? "No hay secuencia e-NCF disponible para este tipo (revisa Ajustes)." : "Próximo e-NCF de la secuencia: " + e + ".");
    }

    private void mostrarCliente() {
        if (cliente == null) { lblCliente.setText("Consumidor final"); lblRnc.setText("Sin RNC"); }
        else { lblCliente.setText(cliente.cliente().getNombre()); lblRnc.setText(cliente.tieneRnc() ? "RNC " + Formato.rnc(cliente.cliente().getRncCedula()) : "Sin RNC"); }
        elegirTipo(cliente != null && cliente.tieneRnc() && "31".equals(cliente.tipoEcf()) ? 1 : 0);
    }

    private static double leer(String s) { try { return Double.parseDouble(s.replace(",", "").trim()); } catch (Exception e) { return 0; } }

    private void calcular(String txt) {
        double c = leer(txt) - totalCobrar;
        boolean ok = c >= 0;
        cambio.setText(ok ? Formato.rd(c) : "Faltan " + Formato.rd(-c));
        cambio.setForeground(ok ? Paleta.OK_TEXTO : Paleta.ERR_TEXTO);
        bloqueCambio.fondo(ok ? Paleta.OK_FONDO : Paleta.ERR_FONDO);
        ((JLabel) bloqueCambio.getComponent(0)).setForeground(ok ? Paleta.OK_TEXTO : Paleta.ERR_TEXTO);
    }

 
    static final class OpcionTarjeta extends JPanel {
        private boolean sel;
        OpcionTarjeta(String titulo, String sub, boolean sel) {
            super(new MigLayout("insets 12 16 12 16, gap 0", "[24!]8[grow]", "[][]"));
            this.sel = sel; setOpaque(false);
            add(new JComponent() {
                { setPreferredSize(new Dimension(20, 20)); }
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = Ui.aa(g);
                    g2.setColor(Color.WHITE); g2.fillOval(0, 0, 19, 19);
                    g2.setColor(OpcionTarjeta.this.sel ? Paleta.VERDE : new Color(0xB8C3CE)); g2.setStroke(new BasicStroke(1.5f)); g2.drawOval(1, 1, 17, 17);
                    if (OpcionTarjeta.this.sel) g2.fillOval(5, 5, 10, 10);
                    g2.dispose();
                }
            }, "spany 2");
            add(Ui.texto(titulo, Tipografia.semibold(15f), Paleta.CARBON), "wrap");
            add(Ui.ayuda(sub));
        }
        void setSel(boolean s) { sel = s; repaint(); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.aa(g);
            Ui.rellenarRedondeado(g2, sel ? new Color(0xF3F8F5) : Color.WHITE, 0, 0, getWidth(), getHeight(), 10);
            Ui.bordeRedondeado(g2, sel ? Paleta.VERDE : Paleta.LINEA, 0, 0, getWidth(), getHeight(), 10, sel ? 2f : 1f);
            g2.dispose();
        }
    }


    static final class BotonPago extends JToggleButton {
        private final String icono;
        BotonPago(String t, String icono) {
            super(t); this.icono = icono;
            setFont(Tipografia.semibold(14f)); setContentAreaFilled(false); setBorderPainted(false); setFocusPainted(false); setOpaque(false);
            setCursor(Ui.mano());
            addChangeListener(e -> repaint());
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.aa(g);
            boolean s = isSelected();
            Ui.rellenarRedondeado(g2, s ? Paleta.AZUL_MARINO : Color.WHITE, 0, 0, getWidth(), getHeight(), 8);
            if (!s) Ui.bordeRedondeado(g2, Paleta.LINEA, 0, 0, getWidth(), getHeight(), 8, 1f);
            Color c = s ? Color.WHITE : Paleta.CARBON;
            g2.setFont(getFont()); FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(getText()), total = 20 + 8 + tw, x = (getWidth() - total) / 2;
            Iconos.pintar(g2, icono, x, (getHeight() - 20) / 2, 20, c);
            g2.setColor(c); g2.drawString(getText(), x + 28, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
