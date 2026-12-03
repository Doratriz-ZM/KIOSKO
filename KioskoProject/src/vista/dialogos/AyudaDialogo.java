package vista.dialogos;

import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import Service.EmpleadoService;
import Service.Servicios;
import Service.Sesion;
import repository.ConexionBD;
import vista.componentes.*;
import vista.marco.Navegador;
import vista.tema.*;

public class AyudaDialogo extends ModalBase {

    private final CardLayout cartas = new CardLayout();
    private final JPanel paginas = Ui.transparente(cartas);

    public AyudaDialogo(int pestana) {
        super("Ayuda y soporte", "Guías de Kiosko y conceptos de facturación electrónica.", 760,
            Graficos.iconoEnRecuadro("ayuda", 44, 22, Paleta.ACERO_SUAVE, Paleta.AZUL_ACERO, 10));
        Segmentado tabs = new Segmentado(pestana, "Guías de uso", "Facturación electrónica", "Soporte");
        cuerpo.add(tabs, "growx, h 44!, wrap, gapbottom 16");
        paginas.add(guias(), "0");
        paginas.add(facturacion(), "1");
        paginas.add(soporte(), "2");
        cuerpo.add(paginas, "growx");
        tabs.alCambiar(i -> { cartas.show(paginas, String.valueOf(i)); paginas.revalidate(); });
        cartas.show(paginas, String.valueOf(pestana));
        resumen("Versión", "Kiosko 1.0", Paleta.CARBON);
        botonPrincipal("Cerrar", null, Navegador::cerrar);
    }



    private JComponent guias() {
        JPanel p = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[grow,fill]"));
        guia(p, "carrito", "Vender y facturar", "Ventas", new String[]{
            "Toca un producto o escanea su código en el buscador y pulsa Enter para agregarlo al carrito.",
            "Usa + y − en el carrito para cambiar cantidades. Kiosko no deja vender más de lo que hay en stock.",
            "Toca «Cambiar» (o F4) para elegir el cliente. Sin cliente se factura a Consumidor final con e-CF 32.",
            "Pulsa FACTURAR (F3), revisa el tipo de comprobante y el pago y toca «Emitir e-CF». El e-NCF sale de la secuencia de Ajustes y el stock baja solo."});
        guia(p, "usuarios", "Clientes", "Clientes", new String[]{
            "«Nuevo cliente» registra empresas (RNC de 9 dígitos, e-CF 31) o personas (cédula de 11 dígitos, e-CF 32).",
            "En la ficha del cliente, «Ver facturas» muestra su historial con filtros y el estado de cuenta en PDF."});
        guia(p, "paquete", "Productos e inventario", "Productos", new String[]{
            "«Nuevo producto» pide código, descripción, precio sin ITBIS, stock inicial y si es gravado (18 %) o exento.",
            "Edita precio, stock o ITBIS en el panel derecho y pulsa «Guardar». El botón de ajustes registra entradas, salidas o un conteo físico.",
            "Los productos con menos de 10 unidades aparecen como «Stock bajo» y generan un aviso en la campana."});
        guia(p, "recibo", "Comprobantes y notas de crédito", "Comprobantes", new String[]{
            "Filtra por período, tipo, estado DGII o busca por e-NCF, cliente o RNC. Toca un encabezado de la tabla para ordenar.",
            "Desde el detalle puedes ver el XML, descargar el PDF, imprimir y emitir una nota de crédito (e-CF 34) de una factura aceptada.",
            "«Exportar» genera Excel, CSV, PDF o un .zip con los XML del período elegido."});
        guia(p, "candado", "Cierre del día y turno de caja", "Reportes", new String[]{
            "En Reportes, «Generar cierre» consolida las facturas de consumo (32) del día en un cierre.",
            "Al terminar tu jornada usa «Cerrar turno y cuadrar caja» en el menú de tu cuenta: cuenta los billetes y Kiosko calcula la diferencia.",
            "«Cambiar de caja» mueve tu sesión a otra caja; si esa caja tiene un turno abierto, lo continúas."});
        guia(p, "engranaje", "Ajustes y usuarios", "Ajustes", new String[]{
            "En Ajustes › General registra los rangos e-NCF autorizados por la DGII («Agregar rango autorizado»).",
            "En Ajustes › Usuarios un administrador crea empleados con rol Cajero, Supervisor o Administrador."});
        return p;
    }

    private void guia(JPanel p, String icono, String titulo, String pagina, String[] pasos) {
        Bloque b = new Bloque(new MigLayout("insets 14 16 14 16, gap 0, wrap 2, fillx", "[]12[grow,fill]"), Color.WHITE, 10).borde(Paleta.LINEA);
        b.add(Graficos.iconoEnRecuadro(icono, 36, 18, Paleta.GRIS_CLARO, Paleta.AZUL_PETROLEO, 8), "spany " + (pasos.length + 1) + ", aligny top");
        JPanel cab = Ui.transparente(new MigLayout("insets 0, gap 0, fillx", "[grow][]"));
        cab.add(Ui.texto(titulo, Tipografia.semibold(15f), Paleta.CARBON));
        JLabel ir = Ui.enlace("Ir a " + pagina);
        Ui.alClic(ir, () -> Navegador.ir(pagina));
        cab.add(ir);
        b.add(cab, "growx, gapbottom 6");
        int n = 1;
        for (String paso : pasos) b.add(Ui.parrafo("<b>" + (n++) + ".</b> " + paso, Tipografia.regular(13f), Paleta.TEXTO_SUAVE, 600), "growx, gaptop 4");
        p.add(b, "growx, gapbottom 10");
    }



    private JComponent facturacion() {
        JPanel p = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[grow,fill]"));
        tema(p, "¿Qué es un e-CF?", "Un comprobante fiscal electrónico es la factura en formato XML, firmada con el certificado digital del negocio y enviada a la DGII, "
            + "que la valida y responde con su estado. La representación impresa (PDF o ticket) incluye un código QR para consultarla.");
        Map<String, String> tipos = new LinkedHashMap<>();
        try { tipos = Servicios.secuencias.tipos(); } catch (Exception e) { tipos.put("31", "Factura de Crédito Fiscal Electrónica"); tipos.put("32", "Factura de Consumo Electrónica"); tipos.put("34", "Nota de Crédito Electrónica"); }
        Bloque t = new Bloque(new MigLayout("insets 14 16 14 16, gap 8 14, wrap 2, fillx", "[][grow]"), Color.WHITE, 10).borde(Paleta.LINEA);
        t.add(Ui.texto("Tipos de e-CF", Tipografia.semibold(15f), Paleta.CARBON), "span 2, gapbottom 2");
        for (Map.Entry<String, String> e : tipos.entrySet()) {
            t.add(new Insignia(e.getKey(), null, "31".equals(e.getKey()) || "32".equals(e.getKey()) || "34".equals(e.getKey()) ? Paleta.AZUL_MARINO : Paleta.TEXTO_TENUE, null, Color.WHITE, Tipografia.semibold(12f), 10, 4, 6));
            t.add(Ui.texto(e.getValue() + uso(e.getKey()), Tipografia.regular(13f), Paleta.CARBON));
        }
        p.add(t, "growx, gapbottom 10");
        tema(p, "Cómo se forma el e-NCF", "Tiene 13 caracteres: la letra <b>E</b>, el tipo de e-CF (2 dígitos) y la secuencia (10 dígitos). Ejemplo: <b>E320000000125</b> "
            + "es la factura de consumo número 125. Los números salen del rango que autoriza la DGII y que registras en Ajustes › Secuencias; cuando un rango se agota o vence hay que solicitar otro.");
        tema(p, "Crédito fiscal (31) o consumo (32)", "Usa <b>31</b> cuando el cliente necesita sustentar costos o ITBIS: exige su RNC o cédula. Usa <b>32</b> para el consumidor final; "
            + "puede ir sin identificación del comprador. Kiosko elige el tipo según el cliente y no deja emitir un 31 sin RNC.");
        tema(p, "Estados en la DGII", "<b>Aceptado</b>: válido. <b>Aceptado condicional</b>: válido con observaciones que conviene revisar. <b>Rechazado</b>: no tiene validez fiscal; "
            + "corrige el problema y reenvíalo. <b>Procesando</b>: la DGII aún no responde. En esta versión la respuesta la simula EnvioDGIIService hasta conectar el servicio real con el certificado.");
        tema(p, "Notas de crédito (34)", "Corrigen o anulan una factura ya aceptada: referencian su e-NCF y llevan el motivo. Kiosko acredita los productos elegidos, "
            + "los devuelve al inventario y solo permite una nota por factura.");
        tema(p, "Cierre del día", "El cierre consolidado agrupa las facturas de consumo (32) del día que aún no están en un cierre y guarda el total vendido. Solo hay un cierre por fecha.");
        Boton dgii = new Boton("Abrir dgii.gov.do", "info", Boton.Tipo.CONTORNO_ACERO, 40);
        dgii.addActionListener(e -> abrir("https://dgii.gov.do"));
        p.add(dgii, "growx 0, gaptop 4");
        return p;
    }

    private static String uso(String tipo) {
        return switch (tipo) {
            case "31", "32", "34" -> "  ·  disponible en Kiosko";
            default -> "";
        };
    }

    private void tema(JPanel p, String titulo, String texto) {
        Bloque b = new Bloque(new MigLayout("insets 14 16 14 16, gap 0, wrap 1, fillx", "[grow,fill]"), Color.WHITE, 10).borde(Paleta.LINEA);
        b.add(Ui.texto(titulo, Tipografia.semibold(15f), Paleta.CARBON), "gapbottom 6");
        b.add(Ui.parrafo(texto, Tipografia.regular(13f), Paleta.TEXTO_SUAVE, 660), "growx");
        p.add(b, "growx, gapbottom 10");
    }


    private JComponent soporte() {
        JPanel p = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[grow,fill]"));
        String tel = ConexionBD.config().getProperty("soporte.telefono", "809-555-0100");
        String correo = ConexionBD.config().getProperty("soporte.correo", "soporte@kiosko.do");
        contacto(p, "telefono", "Soporte técnico", tel + " · lunes a sábado, 8 a. m. – 8 p. m.", null);
        contacto(p, "correo", "Escríbenos", correo, () -> abrir("mailto:" + correo + "?subject=Soporte%20Kiosko"));
        String diag = diagnostico();
        Bloque d = new Bloque(new MigLayout("insets 14 16 14 16, gap 0, wrap 1, fillx", "[grow,fill]"), Paleta.GRIS_CLARO, 10);
        d.add(Ui.texto("Datos para soporte", Tipografia.semibold(15f), Paleta.CARBON), "gapbottom 6");
        JTextArea a = new JTextArea(diag);
        a.setEditable(false); a.setOpaque(false); a.setFont(Tipografia.mono(12f)); a.setForeground(Paleta.CARBON);
        d.add(a, "growx");
        Boton copiar = new Boton("Copiar datos", "copiar", Boton.Tipo.CONTORNO, 38);
        copiar.addActionListener(e -> {
            try { Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(diag), null); } catch (Exception ignored) { }
            Navegador.aviso("Datos copiados", "Pégalos en tu correo a soporte.", Navegador.TipoAviso.INFO);
        });
        d.add(copiar, "growx 0, gaptop 10");
        p.add(d, "growx");
        return p;
    }

    private void contacto(JPanel p, String icono, String titulo, String sub, Runnable accion) {
        Bloque f = new Bloque(new MigLayout("insets 12 14 12 14, gap 0, fillx", "[]14[grow][]", "[][]"), Color.WHITE, 10).borde(Paleta.LINEA);
        f.add(Graficos.iconoEnRecuadro(icono, 38, 20, Paleta.GRIS_CLARO, Paleta.AZUL_PETROLEO, 8), "spany 2");
        f.add(Ui.texto(titulo, Tipografia.semibold(14f), Paleta.CARBON));
        if (accion != null) { f.setCursor(Ui.mano()); Ui.alClic(f, accion); f.add(new JLabel(Iconos.de("derecha", 18, new Color(0x9AA8B6))), "spany 2, wrap"); }
        else f.add(new JLabel(), "spany 2, wrap");
        f.add(Ui.ayuda(sub));
        p.add(f, "growx, gapbottom 10");
    }

    private static String diagnostico() {
        return "Kiosko 1.0 · Java " + System.getProperty("java.version") + " · " + System.getProperty("os.name") + "\n"
             + "Base: " + ConexionBD.descripcion() + "\n"
             + "Usuario: " + (Sesion.empleado() == null ? "—" : Sesion.empleado().getUsuario() + " (" + Sesion.rol().getEtiqueta() + ")") + " · " + Sesion.nombreCaja() + "\n"
             + "Modo pruebas: " + (EmpleadoService.modoPruebas() ? "sí" : "no") + " · Turnos: " + (Servicios.cajas.disponible() ? "activos" : "sin tablas (falta kiosko_usuarios.sql)");
    }

    static void abrir(String uri) {
        try {
            if (Desktop.isDesktopSupported()) {
                if (uri.startsWith("mailto:")) Desktop.getDesktop().mail(new java.net.URI(uri));
                else Desktop.getDesktop().browse(new java.net.URI(uri));
                return;
            }
        } catch (Exception ignored) { }
        Navegador.aviso("No se pudo abrir", uri, Navegador.TipoAviso.ERROR);
    }
}
