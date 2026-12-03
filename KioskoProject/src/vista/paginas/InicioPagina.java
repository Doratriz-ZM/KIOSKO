package vista.paginas;

import java.awt.*;
import java.awt.geom.Line2D;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import model.Producto;
import repository.AlmacenDatos;
import repository.AlmacenDatos.ComprobanteRegistro;
import repository.AlmacenDatos.Resumen;
import repository.AlmacenDatos.VentaDia;
import vista.componentes.*;
import vista.dialogos.DocumentoDialogo;
import vista.marco.Navegador;
import vista.tema.*;


public class InicioPagina extends Pagina {

    public InicioPagina() { super("[grow,fill]16[300:34%:406,fill]", "[]8[]8[grow,fill]"); }

    @Override protected String titulo() { return "Inicio"; }

    @Override protected void construir() throws SQLException {
        LocalDate hoy = LocalDate.now();
        Resumen dia = datos.resumenDia(hoy), ayer = datos.resumenDia(hoy.minusDays(1));
        List<Producto> productos = datos.listarProductos();
        long bajos = productos.stream().filter(AlmacenDatos::stockBajo).count();
        List<VentaDia> semana = datos.ventasPorDia(hoy.minusDays(6), hoy.plusDays(1));
        List<VentaDia> anterior = datos.ventasPorDia(hoy.minusDays(13), hoy.minusDays(6));
        List<ComprobanteRegistro> ultimos = datos.ultimosComprobantes(6);

        Boton nueva = new Boton("Nueva venta", "carrito", Boton.Tipo.PRIMARIO);
        nueva.addActionListener(e -> Navegador.ir("Ventas"));
        add(cabecera(Formato.saludo(), Formato.fechaLarga(hoy) + " · Caja 1", nueva), "span 2, growx, wrap");

        JPanel kpis = Ui.transparente(new MigLayout("insets 0, gap 16, fillx", "[grow,fill][grow,fill][grow,fill][grow,fill]"));
        kpis.add(kpi("Ventas de hoy", Formato.rd(dia.total()), dia.facturas() + (dia.facturas() == 1 ? " factura" : " facturas"),
            Formato.variacion(dia.total(), ayer.total()) + " vs. ayer", dia.total() >= ayer.total() ? Paleta.VERDE : Paleta.ERR_TEXTO, null));
        kpis.add(kpi("Ticket promedio", Formato.rd(dia.ticketPromedio()), "por factura",
            Formato.variacion(dia.ticketPromedio(), ayer.ticketPromedio()), dia.ticketPromedio() >= ayer.ticketPromedio() ? Paleta.VERDE : Paleta.ERR_TEXTO, null));
        boolean problemas = dia.rechazados() > 0 || dia.condicionales() > 0;
        kpis.add(kpi("e-CF aceptados", dia.aceptados() + " / " + dia.ecf(),
            dia.pendientes() + " procesando · " + dia.rechazados() + " rechazado" + (dia.rechazados() == 1 ? "" : "s"),
            problemas ? "Revisar" : "Todo en orden", problemas ? Paleta.ERR_TEXTO : Paleta.VERDE, () -> Navegador.ir("Comprobantes")));
        kpis.add(kpi("Stock bajo", bajos + (bajos == 1 ? " producto" : " productos"), "con menos de " + AlmacenDatos.STOCK_MINIMO + " unidades",
            "Ver inventario", Paleta.AZUL_ACERO, () -> Navegador.ir("Productos")));
        add(kpis, "span 2, growx, wrap");

        add(tarjetaGrafica(semana, anterior));
        add(ultimos(ultimos));
    }

    private JComponent kpi(String etiqueta, String valor, String detalle, String tendencia, Color colorTend, Runnable accion) {
        Tarjeta t = new Tarjeta(new MigLayout()).relleno(18, 20, 18, 20);
        t.setLayout(new MigLayout("insets 0, gap 0, wrap 1"));
        t.add(Ui.texto(etiqueta, Tipografia.semibold(13f), Paleta.TEXTO_SUAVE));
        t.add(Ui.texto(valor, Tipografia.bold(24f), Paleta.CARBON), "gaptop 6");
        t.add(Ui.texto(detalle, Tipografia.regular(13f), Paleta.TEXTO_SUAVE), "gaptop 6");
        JLabel tend = Ui.texto(tendencia, Tipografia.semibold(12f), colorTend);
        if (accion != null) Ui.alClic(tend, accion);
        t.add(tend, "gaptop 4");
        return t;
    }

    private JComponent tarjetaGrafica(List<VentaDia> semana, List<VentaDia> anterior) {
        Tarjeta t = new Tarjeta(new MigLayout()).relleno(20, 24, 16, 24);
        t.setLayout(new MigLayout("insets 0, gap 0, wrap 1, fill", "[grow,fill]", "[][grow,fill][]"));
        JPanel cab = Ui.transparente(new MigLayout("insets 0, gap 0, fillx", "[grow][]"));
        JPanel tt = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1"));
        tt.add(Ui.tituloTarjeta("Ventas de la semana"));
        tt.add(Ui.ayuda("Últimos 7 días comparados con los 7 anteriores"), "gaptop 4");
        cab.add(tt);
        cab.add(leyenda(), "aligny top");
        t.add(cab);

        int n = semana.size();
        double[] act = new double[n], ant = new double[n];
        String[] et = new String[n], larga = new String[n];
        double suma = 0, sumaAnt = 0; int mejor = 0;
        for (int i = 0; i < n; i++) {
            VentaDia v = semana.get(i);
            act[i] = v.total(); ant[i] = i < anterior.size() ? anterior.get(i).total() : 0;
            et[i] = Formato.diaCorto(v.fecha()); larga[i] = Formato.diaCorto(v.fecha()) + " " + Formato.diaMes(v.fecha());
            suma += act[i]; sumaAnt += ant[i];
            if (act[i] > act[mejor]) mejor = i;
        }
        t.add(Graficas.ventasArea(act, ant, et, larga), "hmin 240");
        t.add(Ui.separador(), "gaptop 8");
        JPanel stats = Ui.transparente(new MigLayout("insets 12 0 0 0, gap 0, fillx", "[33%][33%][33%]"));
        String[][] s = {{"Mejor día", suma > 0 ? larga[mejor] : "—"}, {"Promedio diario", Formato.rd(suma / Math.max(1, n))}, {"Vs. semana anterior", Formato.variacion(suma, sumaAnt)}};
        for (int i = 0; i < 3; i++) {
            JPanel c = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1"));
            c.add(Ui.texto(s[i][0], Tipografia.regular(12f), Paleta.TEXTO_SUAVE));
            c.add(Ui.texto(s[i][1], Tipografia.semibold(15f), i == 2 ? (suma >= sumaAnt ? Paleta.VERDE : Paleta.ERR_TEXTO) : Paleta.CARBON), "gaptop 2");
            stats.add(c);
        }
        t.add(stats);
        return t;
    }

    private JComponent leyenda() {
        JPanel p = Ui.transparente(new MigLayout("insets 4 0 0 0, gap 6"));
        p.add(linea(false)); p.add(Ui.texto("Esta semana", Tipografia.semibold(12f), Paleta.CARBON), "gapright 12");
        p.add(linea(true)); p.add(Ui.texto("Anterior", Tipografia.semibold(12f), Paleta.TEXTO_SUAVE));
        return p;
    }

    private JComponent linea(boolean punteada) {
        return new JComponent() {
            { setPreferredSize(new Dimension(18, 10)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                g2.setColor(punteada ? new Color(0x9AA8B6) : Paleta.AZUL_ACERO);
                g2.setStroke(punteada ? new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1f, new float[]{4, 3}, 0) : new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(1, 5, 17, 5));
                g2.dispose();
            }
        };
    }

    private JComponent ultimos(List<ComprobanteRegistro> lista) {
        Tarjeta t = new Tarjeta(new MigLayout()).relleno(20, 24, 12, 24);
        t.setLayout(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[grow,fill]"));
        JPanel cab = Ui.transparente(new MigLayout("insets 0, gap 0, fillx", "[grow][]"));
        cab.add(Ui.tituloTarjeta("Últimos comprobantes"));
        JLabel ver = Ui.enlace("Ver todos");
        Ui.alClic(ver, () -> Navegador.ir("Comprobantes"));
        cab.add(ver);
        t.add(cab, "gapbottom 12");
        if (lista.isEmpty()) t.add(EstadoVacio.vacio("recibo", "Aún no hay comprobantes", "Las facturas que emitas aparecerán aquí."));
        for (ComprobanteRegistro c : lista) {
            t.add(Ui.separador());
            JPanel f = Ui.transparente(new MigLayout("insets 12 0 12 0, gap 0, fillx", "[grow][]", "[][]"));
            f.add(Ui.texto(c.numero(), Tipografia.semibold(14f), Paleta.CARBON));
            f.add(Ui.texto(Formato.rd(c.totalConSigno()), Tipografia.semibold(14f), Paleta.CARBON), "alignx right, wrap");
            f.add(Ui.texto(c.esNotaCredito() ? "Nota de crédito · " + c.clienteNombre() : c.clienteNombre(), Tipografia.regular(12f), Paleta.TEXTO_SUAVE), "gaptop 4");
            f.add(Insignia.estado(c.estado()), "alignx right, gaptop 4");
            if (c.encf() != null) Ui.alClic(f, () -> new DocumentoDialogo(c, 1).abrir());
            t.add(f);
        }
        return t;
    }
}
