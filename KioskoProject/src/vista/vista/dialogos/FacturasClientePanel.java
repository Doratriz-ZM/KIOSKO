package vista.dialogos;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import kiosko.vista.componentes.*;
import kiosko.vista.datos.DatosDemo;
import kiosko.vista.datos.DatosDemo.Cliente;
import kiosko.vista.datos.DatosDemo.Comprobante;
import kiosko.vista.marco.Navegador;
import kiosko.vista.tema.*;

public class FacturasClientePanel extends JPanel {

    public FacturasClientePanel(Cliente c) {
        super(new MigLayout("insets 0, gap 0, wrap 1, fill", "[grow,fill]", "[][][][grow,fill][]"));
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(640, 800));

        JPanel cab = new JPanel(new MigLayout("insets 20 24 20 24, gap 0, fillx", "[]14[]12[grow][]", "[][]")) {
            @Override protected void paintComponent(Graphics g) { g.setColor(Color.WHITE); g.fillRect(0, 0, getWidth(), getHeight()); g.setColor(Paleta.LINEA); g.fillRect(0, getHeight() - 1, getWidth(), 1); }
        };
        Boton cerrar = Boton.icono("derecha", Boton.Tipo.SUAVE, 36, "Cerrar panel");
        cerrar.addActionListener(e -> Navegador.cerrar());
        cab.add(cerrar, "spany 2, aligny center");
        cab.add(Graficos.avatar(c.iniciales(), 44, Paleta.AZUL_ACERO), "spany 2");
        cab.add(Ui.texto(c.nombre(), Tipografia.semibold(18f), Paleta.CARBON), "growx");
        Boton nueva = new Boton("Nueva factura", "mas", Boton.Tipo.PRIMARIO, 40);
        nueva.addActionListener(e -> Navegador.ir("Ventas"));
        cab.add(nueva, "spany 2, wrap");
        JPanel sub = Ui.transparente(new MigLayout("insets 0, gap 10"));
        sub.add(Ui.texto("RNC " + c.rnc(), Tipografia.regular(13f), Paleta.TEXTO_SUAVE));
        sub.add(Insignia.tipoEcf(c.tipoEcf()));
        cab.add(sub, "gaptop 4");
        add(cab);

        JPanel kpis = Ui.transparente(new MigLayout("insets 20 24 0 24, gap 12, fillx", "[grow,fill][grow,fill][grow,fill]"));
        String[][] k = {{"Facturado en noviembre", DatosDemo.rd(c.facturadoMes())}, {"Facturas emitidas", "23"}, {"Notas de crédito (1)", "− RD$ 340.00"}};
        for (String[] x : k) {
            Bloque b = new Bloque(new MigLayout("insets 12 14 12 14, gap 0, wrap 1"), Paleta.GRIS_CLARO, 10);
            b.add(Ui.ayuda(x[0])); b.add(Ui.texto(x[1], Tipografia.bold(17f), Paleta.CARBON), "gaptop 4");
            kpis.add(b);
        }
        add(kpis);

        JPanel filtros = Ui.transparente(new MigLayout("insets 20 24 16 24, gap 12, fillx", "[300!][grow,fill]"));
        filtros.add(new Segmentado(0, "Este mes", "3 meses", "Este año"), "h 44!, growx");
        filtros.add(Campo.lista(null, "Todos los estados", "Aceptado", "Procesando", "Rechazado", "Condicional").icono("filtro"));
        add(filtros);

        List<Tabla.Columna<Comprobante>> cols = List.of(
            Tabla.<Comprobante>col("e-NCF", 150, Comprobante::encf).fuerte(),
            Tabla.<Comprobante>col("Fecha", 110, Comprobante::cliente).color(Paleta.TEXTO_SUAVE),
            Tabla.<Comprobante>colDer("Total", 140, x -> DatosDemo.rd(x.total())).fuerte(),
            Tabla.<Comprobante>col("Estado DGII", 150, x -> Insignia.estado(x.estado())),
            Tabla.<Comprobante>col("", 40, x -> new JLabel(Iconos.de("derecha", 18, new Color(0x9AA8B6)))));
        Tabla<Comprobante> t = new Tabla<>(cols, DatosDemo.FACTURAS_CLIENTE);
        t.setRowSelectionInterval(0, 0);
        t.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { if (e.getClickCount() == 2) { Navegador.cerrar(); new DocumentoDialogo(t.filaSeleccionada().encf(), 1).abrir(); } }
        });
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Paleta.LINEA));
        sp.getViewport().setBackground(Color.WHITE);
        add(sp, "grow");

        JPanel pie = new JPanel(new MigLayout("insets 16 24 16 24, gap 12, fillx", "[grow][][]")) {
            @Override protected void paintComponent(Graphics g) { g.setColor(Color.WHITE); g.fillRect(0, 0, getWidth(), getHeight()); g.setColor(Paleta.LINEA); g.fillRect(0, 0, getWidth(), 1); }
        };
        pie.add(Ui.texto("Mostrando 8 de 23 facturas", Tipografia.regular(13f), Paleta.TEXTO_SUAVE));
        Boton estado = new Boton("Estado de cuenta", "descargar", Boton.Tipo.CONTORNO_ACERO);
        estado.addActionListener(e -> Navegador.aviso("Estado de cuenta descargado", "Colmado_La_Esquina_nov-2026.pdf", Navegador.TipoAviso.EXITO));
        pie.add(estado);
        pie.add(new Boton("Ver más", Boton.Tipo.CONTORNO));
        add(pie);
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
    }


    @Override protected void paintBorder(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(Paleta.LINEA); g2.fillRect(0, 0, 1, getHeight());
        g2.dispose();
    }
}
