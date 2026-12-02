package vista.paginas;

import java.awt.*;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import model.DetalleVenta;
import repository.AlmacenDatos.ComprobanteRegistro;
import repository.AlmacenDatos.EstadoDGII;
import vista.componentes.*;
import vista.dialogos.*;
import vista.marco.Navegador;
import vista.tema.*;


public class ComprobantesPagina extends Pagina {

    private static final String[] PERIODOS = {"Hoy", "Ayer", "Esta semana", "Este mes", "Todos"};
    private static final String[] ESTADOS = {"Estado: todos", "Aceptado", "Procesando", "Rechazado", "Condicional", "Anulado"};

    private List<ComprobanteRegistro> todos = new ArrayList<>();
    private String periodo = "Este mes", tipo = "Todos", texto = "";
    private int estado = 0;
    private JPanel zonaTabla, detalle;

    public ComprobantesPagina() { super("[grow,fill]16[250:28%:320,fill]", "[][][][grow,fill]"); }

    @Override protected String titulo() { return "Comprobantes fiscales"; }

    @Override protected void construir() throws SQLException {
        LocalDate hoy = LocalDate.now();
        switch (periodo) {
            case "Hoy": todos = datos.listarComprobantes(hoy, hoy.plusDays(1)); break;
            case "Ayer": todos = datos.listarComprobantes(hoy.minusDays(1), hoy); break;
            case "Esta semana": todos = datos.listarComprobantes(hoy.with(DayOfWeek.MONDAY), hoy.plusDays(1)); break;
            case "Este mes": todos = datos.listarComprobantes(hoy.withDayOfMonth(1), hoy.plusDays(1)); break;
            default: todos = datos.listarComprobantes();
        }
        Boton exportar = new Boton("Exportar", "descargar", Boton.Tipo.CONTORNO_ACERO);
        exportar.addActionListener(e -> new ExportarDialogo(todos, periodo).abrir());
        add(cabecera("Comprobantes fiscales", "e-CF emitidos y su estado en la DGII", exportar), "span 2, growx, wrap");

        JPanel chips = Ui.transparente(new MigLayout("insets 0, gap 8"));
        ButtonGroup bg = new ButtonGroup();
        String[][] tipos = {{"Todos", "Todos · " + todos.size()}, {"31", "Facturas 31"}, {"32", "Facturas 32"}, {"NCR", "Notas de crédito 34"}, {"CIE", "Cierres"}};
        for (String[] t : tipos) {
            Chip c = new Chip(t[1]); c.setSelected(t[0].equals(tipo));
            c.addActionListener(e -> { tipo = t[0]; mostrarTabla(); });
            bg.add(c); chips.add(c);
        }
        add(chips, "span 2, wrap");

        JPanel filtros = Ui.transparente(new MigLayout("insets 0, gap 12", "[200:300:300][170:220:220][160:200:200]"));
        filtros.add(buscador("Buscar e-NCF, cliente o RNC…", texto, t -> { texto = t; mostrarTabla(); }), "growx");
        Campo per = Campo.lista(null, PERIODOS).icono("calendario");
        JComboBox<?> cbPer = (JComboBox<?>) per.control();
        cbPer.setSelectedItem(periodo);
        cbPer.addActionListener(e -> { periodo = (String) cbPer.getSelectedItem(); SwingUtilities.invokeLater(this::recargar); });
        filtros.add(per, "growx");
        Campo est = Campo.lista(null, ESTADOS).icono("filtro");
        JComboBox<?> cbEst = (JComboBox<?>) est.control();
        cbEst.setSelectedIndex(estado);
        cbEst.addActionListener(e -> { estado = cbEst.getSelectedIndex(); mostrarTabla(); });
        filtros.add(est, "growx");
        add(filtros, "span 2, wrap");

        zonaTabla = Ui.transparente(new BorderLayout());
        detalle = Ui.transparente(new MigLayout("insets 0, fill"));
        add(zonaTabla, "grow");
        add(detalle, "grow");
        mostrarTabla();
    }

    private boolean cumpleEstado(ComprobanteRegistro c) {
        switch (estado) {
            case 1: return c.estado() == EstadoDGII.ACEPTADO;
            case 2: return c.estado() == EstadoDGII.PROCESANDO;
            case 3: return c.estado() == EstadoDGII.RECHAZADO;
            case 4: return c.estado() == EstadoDGII.CONDICIONAL;
            case 5: return c.estado() == EstadoDGII.ANULADO;
            default: return true;
        }
    }

    private void mostrarTabla() {
        zonaTabla.removeAll(); detalle.removeAll();
        List<ComprobanteRegistro> lista = todos.stream().filter(c -> {
            boolean t = tipo.equals("Todos") || (tipo.equals("NCR") ? c.esNotaCredito() : tipo.equals("CIE") ? c.esCierre() : c.esFactura() && tipo.equals(c.tipoEcf()));
            String rnc = c.clienteRnc() == null ? "" : c.clienteRnc();
            boolean x = texto.isEmpty() || c.numero().toLowerCase().contains(texto) || c.clienteNombre().toLowerCase().contains(texto) || rnc.contains(texto.replace("-", ""));
            return t && x && cumpleEstado(c);
        }).collect(Collectors.toList());

        if (lista.isEmpty()) {
            zonaTabla.add(vacio("recibo", "No hay comprobantes", "No se encontraron comprobantes para «" + periodo + "» con estos filtros."));
            detalle.add(vacio("archivo", "Selecciona un comprobante", null), "growx, aligny top");
        } else {
            List<Tabla.Columna<ComprobanteRegistro>> cols = List.of(
                Tabla.<ComprobanteRegistro>col("e-NCF", 146, ComprobanteRegistro::numero).fuerte(),
                Tabla.<ComprobanteRegistro>col("Tipo", 60, c -> c.esCierre() ? "—" : c.esNotaCredito() ? "34" : c.tipoEcf()),
                Tabla.<ComprobanteRegistro>col("Cliente", 176, ComprobanteRegistro::clienteNombre),
                Tabla.<ComprobanteRegistro>col("Fecha", 114, c -> Formato.fecha(c.fecha())).color(Paleta.TEXTO_SUAVE).orden(ComprobanteRegistro::fecha),
                Tabla.<ComprobanteRegistro>colDer("Total", 124, c -> Formato.rd(c.totalConSigno())).fuerte().orden(ComprobanteRegistro::totalConSigno),
                Tabla.<ComprobanteRegistro>col("Estado DGII", 140, c -> Insignia.estado(c.estado())).orden(c -> c.estado().ordinal()));
            Tabla<ComprobanteRegistro> t = new Tabla<>(cols, lista);
            t.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting() && t.filaSeleccionada() != null) mostrar(t.filaSeleccionada()); });
            zonaTabla.add(t.enTarjeta());
            t.setRowSelectionInterval(0, 0);
        }
        zonaTabla.revalidate(); zonaTabla.repaint(); detalle.revalidate(); detalle.repaint();
    }

    private void mostrar(ComprobanteRegistro c) {
        detalle.removeAll();
        Tarjeta t = new Tarjeta(new MigLayout()).relleno(18, 20, 18, 20);
        t.setLayout(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[grow,fill]"));
        t.add(Ui.texto(c.numero(), Tipografia.bold(18f), Paleta.CARBON));
        t.add(Insignia.estado(c.estado()), "growx 0, gaptop 8");
        t.add(Ui.ayuda(c.tipoTexto() + " · " + Formato.fecha(c.fecha())), "gaptop 12");
        if (!c.esCierre()) {
            t.add(Ui.texto(c.clienteNombre(), Tipografia.semibold(14f), Paleta.CARBON), "gaptop 8");
            if (c.clienteRnc() != null) t.add(Ui.ayuda("RNC " + Formato.rnc(c.clienteRnc())), "gaptop 2");
        }
        if (c.esNotaCredito()) {
            t.add(Ui.ayuda("Sobre la factura " + (c.encfOrigen() == null ? "—" : c.encfOrigen())), "gaptop 6");
            t.add(Ui.parrafo("Motivo: " + (c.motivo() == null ? "—" : c.motivo()), Tipografia.regular(13f), Paleta.CARBON, 260), "gaptop 4");
        }
        t.add(Ui.separador(), "gaptop 12, gapbottom 10");
        for (DetalleVenta d : c.detalles())
            t.add(filaValor(d.getProducto().getNombre() + " × " + d.getCantidad(), Formato.rd(d.getSubtotal()), Tipografia.regular(13f), Tipografia.semibold(13f), Paleta.CARBON, Paleta.CARBON), "gapbottom 6");
        if (!c.detalles().isEmpty()) t.add(Ui.separador(), "gaptop 4, gapbottom 10");
        t.add(filaValor("Subtotal", Formato.rd(c.subtotal()), Tipografia.regular(13f), Tipografia.semibold(13f), Paleta.TEXTO_SUAVE, Paleta.CARBON), "gapbottom 4");
        t.add(filaValor("ITBIS", Formato.rd(c.itbis()), Tipografia.regular(13f), Tipografia.semibold(13f), Paleta.TEXTO_SUAVE, Paleta.CARBON), "gapbottom 8");
        t.add(filaValor("Total", Formato.rd(c.totalConSigno()), Tipografia.bold(15f), Tipografia.bold(17f), Paleta.CARBON, Paleta.CARBON), "gapbottom 14");
        Bloque av;
        switch (c.estado()) {
            case RECHAZADO: av = aviso("error", "Rechazado por la DGII. Corrige el comprobante y reenvíalo.", Paleta.ERR_FONDO, Paleta.ERR_TEXTO); break;
            case CONDICIONAL: av = aviso("alerta", "Aceptado con observaciones. Revisa la respuesta de la DGII.", Paleta.COND_FONDO, Paleta.COND_TEXTO); break;
            case ACEPTADO: av = aviso("ok", "Aceptado por la DGII.", Paleta.OK_FONDO, Paleta.OK_TEXTO); break;
            case ANULADO: av = aviso("cerrar", "Comprobante anulado. No suma en ventas.", Paleta.GRIS_CLARO, Paleta.TEXTO_SUAVE); break;
            default: av = aviso("reloj", "Pendiente de respuesta de la DGII.", Paleta.ACERO_SUAVE, Paleta.AZUL_ACERO);
        }
        t.add(av, "gapbottom 12");
        if (c.encf() != null && !c.esCierre()) {
            JPanel b = Ui.transparente(new MigLayout("insets 0, gap 12, fillx", "[grow,fill][grow,fill]"));
            Boton xml = new Boton("XML", "descargar", Boton.Tipo.CONTORNO_ACERO, 40);
            xml.addActionListener(e -> new DocumentoDialogo(c, 0).abrir());
            Boton pdf = new Boton("PDF", "archivo", Boton.Tipo.CONTORNO_ACERO, 40);
            pdf.addActionListener(e -> new DocumentoDialogo(c, 1).abrir());
            b.add(xml); b.add(pdf);
            t.add(b, "gapbottom 10");
        }
        if (c.estado() == EstadoDGII.RECHAZADO) {
            Boton reenviar = new Boton("Reenviar a la DGII", "refrescar", Boton.Tipo.OSCURO);
            reenviar.addActionListener(e -> {
                java.util.List<String> errores = Service.Servicios.facturacion().obtenerErroresDGII(c.comprobante());
                if (vista.dialogos.ModalBase.intentar("No se pudo reenviar", () -> {
                        Service.Servicios.envioDGII().enviar(c.comprobante());
                        Service.Servicios.envioDGII().resolver(c.comprobante());
                    })) {
                    Navegador.recargar();
                    if (errores.isEmpty()) Navegador.aviso("Comprobante aceptado", c.numero(), Navegador.TipoAviso.EXITO);
                    else Navegador.aviso("Sigue rechazado", String.join(" · ", errores), Navegador.TipoAviso.ERROR);
                }
            });
            t.add(reenviar);
        } else if (c.esFactura() && c.estado() == EstadoDGII.ACEPTADO) {
            Boton nc = new Boton("Emitir nota de crédito", "deshacer", Boton.Tipo.OSCURO);
            nc.addActionListener(e -> new NotaCreditoDialogo(c).abrir());
            t.add(nc);
        }
        detalle.add(desplazable(t), "grow");
        detalle.revalidate(); detalle.repaint();
    }

    private static Bloque aviso(String icono, String texto, Color fondo, Color color) {
        Bloque b = new Bloque(new MigLayout("insets 10 12 10 12, gap 8", "[][grow]"), fondo, 8);
        b.add(new JLabel(Iconos.de(icono, 18, color)), "aligny top");
        b.add(Ui.parrafo(texto, Tipografia.regular(12f), color, 230));
        return b;
    }
}
