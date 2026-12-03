package vista.paginas;

import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Properties;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import model.DetalleVenta;
import repository.AlmacenDatos.ComprobanteRegistro;
import repository.AlmacenDatos.Secuencia;
import repository.ConexionBD;
import vista.componentes.*;
import vista.dialogos.Dialogos;
import vista.marco.Navegador;
import vista.tema.*;


public class AjustesPagina extends Pagina {

    private int pestana = 0;

    public AjustesPagina() { super("[grow,fill]", "[][][grow,fill]"); }

    @Override protected String titulo() { return "Ajustes"; }

    @Override protected void construir() throws SQLException {
        List<Secuencia> secuencias = datos.listarSecuencias();
        ComprobanteRegistro ultima = datos.ultimosComprobantes(10).stream().filter(ComprobanteRegistro::esFactura).findFirst().orElse(null);

        add(cabecera("Ajustes", "Datos del negocio, secuencias de e-NCF, usuarios e impresión"), "growx, wrap");
        CardLayout cartas = new CardLayout();
        JPanel secciones = new JPanel(cartas);
        secciones.setOpaque(false);
        secciones.add(general(secuencias), "0");
        secciones.add(usuarios(), "1");
        secciones.add(impresion(ultima), "2");
        Segmentado tabs = new Segmentado(pestana, "General", "Usuarios", "Impresión");
        tabs.alCambiar(i -> { pestana = i; cartas.show(secciones, String.valueOf(i)); });
        add(tabs, "w 420!, h 44!, wrap");
        add(secciones, "grow");
        cartas.show(secciones, String.valueOf(pestana));
    }

    public static String empresa(String clave, String porDefecto) { return ConexionBD.config().getProperty("empresa." + clave, porDefecto); }

    private JComponent general(List<Secuencia> secuencias) {
        JPanel p = Ui.transparente(new MigLayout("insets 0, gap 16, fill", "[grow,fill][grow,fill]", "[grow,fill]"));
        Tarjeta n = new Tarjeta(new MigLayout()).relleno(20, 24, 20, 24);
        n.setLayout(new MigLayout("insets 0, gap 16 12, wrap 2, fillx", "[grow,fill][grow,fill]", ""));
        n.add(Ui.tituloTarjeta("Datos del negocio"), "span 2");
        n.add(Ui.ayuda("Se guardan en kiosko.properties y salen en el PDF y el XML."), "span 2, gapbottom 4");
        n.add(Campo.texto("Razón social", empresa("nombre", ""), "Nombre del negocio"), "span 2");
        n.add(Campo.texto("RNC", empresa("rnc", ""), "9 dígitos"));
        n.add(Campo.texto("Teléfono", empresa("telefono", ""), "809-000-0000").icono("telefono"));
        n.add(Campo.texto("Dirección", empresa("direccion", ""), "Calle, número, ciudad"), "span 2");

        n.add(Ui.texto("Base de datos", Tipografia.semibold(13f), Paleta.TEXTO_SUAVE), "span 2, gaptop 4");
        Properties cfg = ConexionBD.config();
        Bloque bd = new Bloque(new MigLayout("insets 12 14 12 14, gap 0, fillx", "[]12[grow][]", "[][]"), Paleta.GRIS_CLARO, 10);
        bd.add(new JLabel(Iconos.de("archivar", 22, Paleta.AZUL_PETROLEO)), "spany 2");
        bd.add(Ui.texto(cfg.getProperty("base") + " en " + cfg.getProperty("servidor"), Tipografia.semibold(14f), Paleta.CARBON));
        Boton probar = new Boton("Probar", null, Boton.Tipo.CONTORNO_ACERO, 36);
        probar.addActionListener(e -> {
            try (Connection c = ConexionBD.abrir()) {
                Navegador.aviso("Conexión correcta", c.getMetaData().getDatabaseProductName() + " " + c.getMetaData().getDatabaseProductVersion(), Navegador.TipoAviso.EXITO);
            } catch (SQLException ex) { Navegador.aviso("No se pudo conectar", ex.getMessage(), Navegador.TipoAviso.ERROR); }
        });
        bd.add(probar, "spany 2, wrap");
        bd.add(Ui.ayuda(Boolean.parseBoolean(cfg.getProperty("seguridadIntegrada", "true")) ? "Autenticación de Windows" : "Usuario de SQL Server"));
        n.add(bd, "span 2");

        n.add(Ui.texto("Certificado digital", Tipografia.semibold(13f), Paleta.TEXTO_SUAVE), "span 2, gaptop 4");
        Bloque cert = new Bloque(new MigLayout("insets 12 14 12 14, gap 0, fillx", "[]12[grow][]", "[][]"), Paleta.GRIS_CLARO, 10).borde(Paleta.LINEA);
        cert.add(new JLabel(Iconos.de("escudo", 22, Paleta.TEXTO_SUAVE)), "spany 2");
        cert.add(Ui.texto("Sin certificado instalado", Tipografia.semibold(14f), Paleta.CARBON));
        JLabel inst = Ui.enlace("Instalar");
        Ui.alClic(inst, Dialogos::reemplazarCertificado);
        cert.add(inst, "spany 2, wrap");
        cert.add(Ui.ayuda("Necesario para firmar los e-CF"));
        n.add(cert, "span 2");
        p.add(n, "aligny top");

        Tarjeta s = new Tarjeta(new MigLayout()).relleno(20, 24, 20, 24);
        s.setLayout(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[grow,fill]"));
        s.add(Ui.tituloTarjeta("Secuencias e-NCF"));
        s.add(Ui.ayuda("Rangos autorizados por la DGII (tabla SecuenciaNCF)"), "gaptop 4, gapbottom 16");
        if (secuencias.isEmpty()) s.add(EstadoVacio.vacio("recibo", "No hay secuencias configuradas", null));
        for (Secuencia q : secuencias) {
            Bloque b = new Bloque(new MigLayout("insets 14 16 14 16, gap 0, fillx", "[]10[grow][]", "[]10[]10[]"), Paleta.GRIS_CLARO, 10);
            b.add(new Insignia(q.tipo(), null, Paleta.AZUL_MARINO, null, Color.WHITE, Tipografia.semibold(12f), 10, 4, 6));
            b.add(Ui.texto(q.nombre(), Tipografia.semibold(14f), Paleta.CARBON), "wmin 0");
            b.add(Ui.ayuda(q.vence() == null ? "Sin vencimiento" : "Vence " + Formato.fecha(q.vence())), "wrap");
            b.add(Ui.texto("Próximo: " + q.proximo(), Tipografia.semibold(13f), Paleta.CARBON), "span 2");
            b.add(Ui.ayuda(Formato.entero(q.actual()) + " / " + Formato.entero(q.maximo()) + " usados"), "wrap");
            b.add(Graficas.barra(q.uso(), q.uso() > 0.9 ? Paleta.COND_TEXTO : Paleta.AZUL_ACERO, 8), "span 3, growx");
            s.add(b, "gapbottom 12");
        }
        Boton ag = new Boton("Agregar rango autorizado", "mas", Boton.Tipo.CONTORNO_ACERO);
        ag.addActionListener(e -> Dialogos.agregarRango());
        s.add(ag, "gaptop 4");
        p.add(s, "aligny top");
        return desplazable(p);
    }

    private JComponent usuarios() {
        JPanel p = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1, fill", "[grow,fill]", "[][grow,fill]"));
        JPanel cab = Ui.transparente(new MigLayout("insets 0, gap 12, fillx", "[grow][]"));
        cab.add(Ui.texto("Usuarios y permisos", Tipografia.semibold(14f), Paleta.TEXTO_SUAVE));
        boolean admin = Service.Sesion.rol().puedeAdministrar();
        Boton n = new Boton("Nuevo usuario", "mas", Boton.Tipo.PRIMARIO);
        n.addActionListener(e -> Dialogos.nuevoUsuario());
        n.setEnabled(admin);
        cab.add(n);
        p.add(cab, "gapbottom 12");
        List<model.Empleado> lista;
        try { lista = Service.Servicios.empleados.listar(); }
        catch (SQLException e) {
            Tarjeta t = new Tarjeta(new BorderLayout());
            t.add(EstadoVacio.vacio("usuarios", "Faltan las tablas de usuarios", e.getMessage()));
            p.add(t, "grow");
            return p;
        }
        if (!admin) p.add(Ui.ayuda("Solo un administrador puede crear o editar usuarios."), "gapbottom 8");
        List<Tabla.Columna<model.Empleado>> cols = List.of(
            Tabla.<model.Empleado>col("", 56, u -> Graficos.avatar(u.getIniciales(), 32, u.isActivo() ? Paleta.AZUL_ACERO : Paleta.TEXTO_TENUE)),
            Tabla.<model.Empleado>col("Nombre", 220, model.Empleado::getNombre).fuerte(),
            Tabla.<model.Empleado>col("Usuario", 140, model.Empleado::getUsuario),
            Tabla.<model.Empleado>col("Rol", 150, u -> u.getRol().getEtiqueta()),
            Tabla.<model.Empleado>col("Teléfono", 130, u -> u.getTelefono() == null ? "—" : u.getTelefono()),
            Tabla.<model.Empleado>col("Estado", 120, u -> u.isActivo() ? Insignia.suave("Activo", Paleta.OK_FONDO, Paleta.OK_TEXTO) : Insignia.suave("Inactivo", Paleta.GRIS_CLARO, Paleta.TEXTO_SUAVE)).orden(u -> u.isActivo() ? 0 : 1));
        Tabla<model.Empleado> t = new Tabla<>(cols, lista);
        t.setToolTipText(admin ? "Doble clic para editar" : null);
        t.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                model.Empleado u = t.filaSeleccionada();
                if (e.getClickCount() == 2 && u != null && admin) Dialogos.usuario(u);
            }
        });
        p.add(t.enTarjeta(), "grow");
        return p;
    }

    private JComponent impresion(ComprobanteRegistro ultima) {
        JPanel p = Ui.transparente(new MigLayout("insets 0, gap 16, fill", "[grow,fill][360!,fill]", "[top]"));
        Tarjeta c = new Tarjeta(new MigLayout()).relleno(20, 24, 20, 24);
        c.setLayout(new MigLayout("insets 0, gap 16 12, wrap 2, fillx", "[grow,fill][grow,fill]"));
        c.add(Ui.tituloTarjeta("Impresora de tickets"), "span 2, gapbottom 4");
        String[] impresoras = javax.print.PrintServiceLookup.lookupPrintServices(null, null).length == 0 ? new String[]{"Sin impresoras instaladas"}
            : java.util.Arrays.stream(javax.print.PrintServiceLookup.lookupPrintServices(null, null)).map(javax.print.PrintService::getName).toArray(String[]::new);
        c.add(Campo.lista("Impresora", impresoras).icono("imprimir"), "span 2");
        c.add(Campo.lista("Ancho del papel", "80 mm", "58 mm"));
        c.add(Campo.lista("Copias por venta", "1", "2"));
        String[][] op = {{"Imprimir automáticamente al facturar", "1"}, {"Mostrar logo en el ticket", "1"}, {"Incluir código QR del e-CF", "1"}, {"Abrir gaveta de dinero", "0"}};
        for (String[] o : op) {
            JPanel f = Ui.transparente(new MigLayout("insets 6 0 6 0, gap 0, fillx", "[grow][]"));
            f.add(Ui.texto(o[0], Tipografia.regular(14f), Paleta.CARBON));
            f.add(new Interruptor(o[1].equals("1")));
            c.add(f, "span 2");
        }
        c.add(Campo.texto("Mensaje al pie del ticket", "¡Gracias por su compra!", null), "span 2");
        p.add(c);

        Tarjeta v = new Tarjeta(new MigLayout()).relleno(20, 24, 20, 24);
        v.setLayout(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[grow,fill]"));
        v.add(Ui.tituloTarjeta("Vista previa"));
        v.add(Ui.ayuda(ultima == null ? "Ticket de 80 mm" : "Última factura: " + ultima.numero()), "gaptop 4, gapbottom 14");
        if (ultima == null) v.add(EstadoVacio.vacio("recibo", "Aún no hay facturas", "La vista previa usa la última factura emitida."));
        else v.add(ticket(ultima), "alignx center, growx 0");
        p.add(v);
        return desplazable(p);
    }

    private JComponent ticket(ComprobanteRegistro f) {
        List<DetalleVenta> l = f.detalles();
        int alto = 330 + l.size() * 15;
        return new JComponent() {
            { setPreferredSize(new Dimension(260, alto)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                Ui.sombra(g2, 0, 0, 260, alto, 2, 4, 0.10f, 2);
                g2.setColor(Color.WHITE); g2.fillRect(0, 0, 260, alto);
                SvgMini.dibujar(g2, Ilustraciones.LOGO, Ilustraciones.LOGO_VB, 116, 16, 28, 28, null, 1);
                int y = 62;
                y = c(g2, empresa("nombre", "Mi negocio"), y, Tipografia.bold(11f));
                y = c(g2, "RNC " + Formato.rnc(empresa("rnc", "")), y, Tipografia.mono(9f));
                y = guion(g2, y);
                y = c(g2, f.tipoTexto().toUpperCase(), y, Tipografia.bold(9f));
                y = c(g2, "e-NCF " + f.encf(), y, Tipografia.mono(9f));
                y = c(g2, Formato.fecha(f.fecha()) + "  Caja 1", y, Tipografia.mono(9f));
                y = guion(g2, y);
                for (DetalleVenta d : l) {
                    String n = d.getCantidad() + " " + d.getProducto().getNombre();
                    if (n.length() > 24) n = n.substring(0, 24);
                    y = fila(g2, n, Formato.monto(d.getSubtotal()), y, Tipografia.mono(9f));
                }
                y = guion(g2, y);
                y = fila(g2, "SUBTOTAL", Formato.monto(f.subtotal()), y, Tipografia.mono(9f));
                y = fila(g2, "ITBIS", Formato.monto(f.itbis()), y, Tipografia.mono(9f));
                y = fila(g2, "TOTAL RD$", Formato.monto(f.total()), y + 2, Tipografia.bold(11f));
                y = guion(g2, y);
                c(g2, "¡Gracias por su compra!", y + 6, Tipografia.semibold(10f));
                g2.dispose();
            }
            int c(Graphics2D g, String s, int y, Font fu) { g.setFont(fu); g.setColor(Paleta.CARBON); g.drawString(s, (260 - g.getFontMetrics().stringWidth(s)) / 2f, y); return y + 15; }
            int fila(Graphics2D g, String a, String b, int y, Font fu) { g.setFont(fu); g.setColor(Paleta.CARBON); g.drawString(a, 18, y); g.drawString(b, 242 - g.getFontMetrics().stringWidth(b), y); return y + 15; }
            int guion(Graphics2D g, int y) { g.setColor(Paleta.TEXTO_TENUE); g.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[]{3, 3}, 0)); g.drawLine(18, y - 6, 242, y - 6); return y + 10; }
        };
    }
}
