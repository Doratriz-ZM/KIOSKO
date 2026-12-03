package vista.paginas;

import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import repository.AlmacenDatos.ProductoVendido;
import repository.AlmacenDatos.Resumen;
import repository.AlmacenDatos.VentaDia;
import vista.componentes.*;
import vista.dialogos.Dialogos;
import vista.dialogos.ExportarDialogo;
import vista.tema.*;


public class ReportesPagina extends Pagina {

    private int dias = 7;

    public ReportesPagina() { super("[grow,fill]16[320:38%:456,fill]", "[][]8[grow,fill]"); }

    @Override protected String titulo() { return "Reportes"; }

    @Override protected void construir() throws SQLException {
        LocalDate hoy = LocalDate.now();
        Resumen dia = datos.resumenDia(hoy);
        List<VentaDia> ventas = datos.ventasPorDia(hoy.minusDays(dias - 1), hoy.plusDays(1));
        Resumen periodo = datos.resumen(hoy.minusDays(dias - 1), hoy.plusDays(1));
        Resumen anterior = datos.resumen(hoy.minusDays(2L * dias - 1), hoy.minusDays(dias - 1));
        List<ProductoVendido> top = datos.masVendidos(hoy.minusDays(dias - 1), hoy.plusDays(1), 6);

        Campo per = Campo.lista(null, "Últimos 7 días", "Últimos 14 días", "Últimos 30 días").icono("calendario");
        JComboBox<?> cb = (JComboBox<?>) per.control();
        int[] opciones = {7, 14, 30};
        cb.setSelectedIndex(dias == 7 ? 0 : dias == 14 ? 1 : 2);
        cb.addActionListener(e -> { dias = opciones[cb.getSelectedIndex()]; SwingUtilities.invokeLater(this::recargar); });
        Boton exportar = new Boton("Exportar", "descargar", Boton.Tipo.CONTORNO_ACERO);
        exportar.addActionListener(e -> {
            try { new ExportarDialogo(datos.listarComprobantes(hoy.minusDays(dias - 1), hoy.plusDays(1)), "Últimos " + dias + " días").abrir(); }
            catch (SQLException ex) { vista.marco.Navegador.aviso("No se pudo leer la base", ex.getMessage(), vista.marco.Navegador.TipoAviso.ERROR); }
        });
        JPanel acc = Ui.transparente(new MigLayout("insets 0, gap 12")); acc.add(per, "w 200!"); acc.add(exportar);
        add(cabecera("Reportes", "Ventas, cierres y productos", acc), "span 2, growx, wrap");

        //cierre 
        Bloque cierre = new Bloque(new MigLayout("insets 20 28 20 24, gap 0, fillx", "[]push[]40[]40[]40[]", "[][][]"), Paleta.AZUL_PETROLEO, 12);
        cierre.add(Ui.texto("Cierre consolidado · Hoy " + Formato.fecha(hoy) + (dia.cerrado() ? " · generado" : ""), Tipografia.semibold(13f), Paleta.MENU_TEXTO), "wrap");
        cierre.add(Ui.texto(Formato.rd(dia.total()), Tipografia.bold(30f), Color.WHITE), "gaptop 4");
        String[][] m = {{"Subtotal", Formato.rd(dia.subtotal())}, {"ITBIS", Formato.rd(dia.itbis())}, {"Notas de crédito", Formato.rd(-dia.totalNotas())}};
        for (String[] x : m) {
            JPanel c = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1"));
            c.add(Ui.texto(x[0], Tipografia.semibold(13f), Paleta.MENU_TEXTO));
            c.add(Ui.texto(x[1], Tipografia.semibold(17f), Color.WHITE), "gaptop 4");
            cierre.add(c, "spany 2, aligny center");
        }
        Boton gen = new Boton(dia.cerrado() ? "Ver cierre" : "Generar cierre", "ok", Boton.Tipo.PRIMARIO, 48);
        gen.addActionListener(e -> Dialogos.generarCierre(dia));
        cierre.add(gen, "spany 2, aligny center, wrap");
        cierre.add(Ui.texto(dia.facturas() + (dia.facturas() == 1 ? " factura" : " facturas") + " · " + dia.notas() + (dia.notas() == 1 ? " nota de crédito" : " notas de crédito"),
            Tipografia.regular(13f), Paleta.MENU_TEXTO), "gaptop 6");
        add(cierre, "span 2, growx, wrap");

        //venta
        Tarjeta g = new Tarjeta(new MigLayout()).relleno(20, 24, 20, 24);
        g.setLayout(new MigLayout("insets 0, gap 0, wrap 1, fill", "[grow,fill]", "[][grow,fill]"));
        JPanel cab = Ui.transparente(new MigLayout("insets 0, gap 0, fillx", "[grow][]", "[][]"));
        cab.add(Ui.tituloTarjeta("Ventas por día"));
        cab.add(Ui.texto(Formato.rd(periodo.total()), Tipografia.bold(20f), Paleta.CARBON), "alignx right, wrap");
        cab.add(Ui.ayuda("Últimos " + dias + " días"), "gaptop 4");
        cab.add(Ui.texto(Formato.variacion(periodo.total(), anterior.total()) + " vs. período anterior", Tipografia.semibold(12f),
            periodo.total() >= anterior.total() ? Paleta.VERDE : Paleta.ERR_TEXTO), "alignx right, gaptop 4");
        g.add(cab);
        int n = ventas.size();
        String[] d = new String[n], f = new String[n]; double[] v = new double[n];
        for (int i = 0; i < n; i++) { d[i] = Formato.diaCorto(ventas.get(i).fecha()); f[i] = Formato.diaMes(ventas.get(i).fecha()); v[i] = ventas.get(i).total(); }
        g.add(Graficas.ventasPorDia(d, f, v), "grow, hmin 280");
        add(g);

        //mayor cantidad
        Tarjeta topT = new Tarjeta(new MigLayout()).relleno(20, 24, 20, 24);
        topT.setLayout(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[grow,fill]"));
        topT.add(Ui.tituloTarjeta("Productos más vendidos"));
        topT.add(Ui.ayuda("Unidades en los últimos " + dias + " días"), "gaptop 4, gapbottom 16");
        if (top.isEmpty()) topT.add(EstadoVacio.vacio("grafica", "Sin ventas en el período", null));
        int max = top.isEmpty() ? 1 : Math.max(1, top.get(0).unidades());
        for (int i = 0; i < top.size(); i++) {
            ProductoVendido pv = top.get(i);
            JPanel fila = Ui.transparente(new MigLayout("insets 0, gap 0, fillx", "[20!]8[44!]12[grow]12[70!]", "[][]"));
            fila.add(Ui.texto(String.valueOf(i + 1), Tipografia.bold(14f), Paleta.TEXTO_SUAVE), "spany 2");
            fila.add(Graficos.fotoProducto(pv.producto(), 44, 44, 8), "spany 2, h 44!");
            fila.add(Ui.texto(pv.producto().getNombre(), Tipografia.semibold(14f), Paleta.CARBON), "wmin 0");
            JLabel u = Ui.texto(Formato.entero(pv.unidades()) + " u", Tipografia.semibold(14f), Paleta.CARBON); u.setHorizontalAlignment(SwingConstants.RIGHT);
            fila.add(u, "spany 2, growx, wrap");
            fila.add(Graficas.barra(pv.unidades() / (double) max, i == 0 ? Paleta.VERDE : Paleta.AZUL_ACERO, 6), "growx, gaptop 8");
            topT.add(fila, "gapbottom 18");
        }
        add(desplazable(topT));
    }
}
