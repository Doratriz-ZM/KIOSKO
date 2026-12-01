package vista.dialogos;

import java.awt.*;
import java.util.function.BiConsumer;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import kiosko.vista.componentes.*;
import kiosko.vista.datos.DatosDemo;
import kiosko.vista.datos.DatosDemo.Cliente;
import kiosko.vista.datos.DatosDemo.Producto;
import kiosko.vista.marco.Navegador;
import kiosko.vista.tema.*;

public final class Dialogos {
    private Dialogos() {}



    public static void confirmar(String titulo, String mensaje, String textoAccion, boolean peligro, Runnable accion) {
        JComponent icono = Graficos.iconoEnRecuadro(peligro ? "alerta" : "info", 44, 22, peligro ? Paleta.ERR_FONDO : Paleta.ACERO_SUAVE, peligro ? Paleta.ERR_TEXTO : Paleta.AZUL_ACERO, 10);
        ModalBase m = new ModalBase(titulo, null, 460, icono);
        m.cuerpo.add(Ui.parrafo(mensaje, Tipografia.regular(14f), Paleta.TEXTO_SUAVE, 360), "gapleft 58");
        m.botonCancelar();
        Boton fin = peligro ? new BotonRojo(textoAccion) : new Boton(textoAccion, Boton.Tipo.PRIMARIO);
        fin.addActionListener(e -> { Navegador.cerrar(); accion.run(); });
        m.pieDer.add(fin, "wmin 140");
        m.abrir();
    }


    static final class BotonRojo extends Boton {
        BotonRojo(String t) { super(t, null, Tipo.OSCURO, 44); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.aa(g);
            Ui.rellenarRedondeado(g2, getModel().isRollover() ? new Color(0x8A2828) : Paleta.ERR_TEXTO, 0, 0, getWidth(), getHeight(), 8);
            g2.dispose();
            Graphics2D g3 = (Graphics2D) g.create();
            g3.setFont(getFont()); g3.setColor(Color.WHITE);
            g3.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            FontMetrics fm = g3.getFontMetrics();
            g3.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g3.dispose();
        }
    }

    public static void confirmarSalir() {
        confirmar("¿Cerrar sesión?", "Tu turno en Caja 1 seguirá abierto. Para cuadrar la caja usa «Cerrar turno» en el menú de tu cuenta.", "Cerrar sesión", true, Navegador::cerrarSesion);
    }


    public static void seleccionarCliente(BiConsumer<String, String> alElegir) {
        ModalBase m = new ModalBase("Seleccionar cliente", "Busca por nombre, RNC o cédula.", 560);
        m.cuerpo.add(Campo.texto(null, "", "Buscar cliente…").icono("buscar"), "growx, wrap, gapbottom 12");
        JPanel lista = Ui.transparente(new MigLayout("insets 0, gap 6, wrap 1, fillx", "[grow,fill]"));
        for (Cliente c : DatosDemo.CLIENTES) {
            Bloque f = new Bloque(new MigLayout("insets 10 12 10 12, gap 0", "[]12[grow][]", "[][]"), Color.WHITE, 10).borde(Paleta.LINEA);
            f.setCursor(Ui.mano());
            f.add(Graficos.avatar(c.iniciales(), 36, c.tipoEcf().equals("31") ? Paleta.AZUL_ACERO : Paleta.AZUL_PETROLEO), "spany 2");
            f.add(Ui.texto(c.nombre(), Tipografia.semibold(14f), Paleta.CARBON));
            f.add(Insignia.tipoEcf(c.tipoEcf()), "spany 2, wrap");
            f.add(Ui.ayuda(c.rnc().equals("—") ? "Sin RNC" : "RNC " + c.rnc()));
            String tipo = c.tipoEcf().equals("31") ? "e-CF 31 · Crédito fiscal" : "e-CF 32 · Factura de consumo";
            Ui.alClic(f, () -> { Navegador.cerrar(); alElegir.accept(c.nombre(), tipo); });
            lista.add(f);
        }
        JScrollPane sp = new JScrollPane(lista);
        sp.setBorder(BorderFactory.createEmptyBorder()); sp.setOpaque(false); sp.getViewport().setOpaque(false);
        m.cuerpo.add(sp, "growx, h 330!");
        Boton nuevo = new Boton("Nuevo cliente", "mas", Boton.Tipo.CONTORNO_ACERO);
        nuevo.addActionListener(e -> new NuevoClienteDialogo(null).abrir());
        m.pieIzq.add(nuevo);
        m.botonCancelar();
        m.abrir();
    }

    public static void facturaEmitida(String encf, double total, double cambio, String cliente) {
        ModalBase m = new ModalBase("Factura emitida", "El e-CF se envió a la DGII para su validación.", 520,
            Graficos.iconoEnRecuadro("ok", 44, 24, Paleta.OK_FONDO, Paleta.OK_TEXTO, 22));
        Bloque b = new Bloque(new MigLayout("insets 16 18 16 18, gap 8, wrap 2, fillx", "[grow][]"), Paleta.GRIS_CLARO, 10);
        b.add(Ui.ayuda("e-NCF")); b.add(Ui.texto(encf, Tipografia.semibold(14f), Paleta.CARBON), "alignx right");
        b.add(Ui.ayuda("Cliente")); b.add(Ui.texto(cliente, Tipografia.semibold(14f), Paleta.CARBON), "alignx right");
        b.add(Ui.ayuda("Estado DGII")); b.add(Insignia.estado(DatosDemo.EstadoDGII.PROCESANDO), "alignx right");
        b.add(Ui.separador(), "span 2, growx");
        b.add(Ui.texto("Total cobrado", Tipografia.semibold(14f), Paleta.CARBON)); b.add(Ui.texto(DatosDemo.rd(total), Tipografia.bold(20f), Paleta.CARBON), "alignx right");
        if (cambio > 0) { b.add(Ui.texto("Cambio entregado", Tipografia.semibold(14f), Paleta.VERDE)); b.add(Ui.texto(DatosDemo.rd(cambio), Tipografia.bold(16f), Paleta.VERDE), "alignx right"); }
        m.cuerpo.add(b, "growx");
        JPanel acc = Ui.transparente(new MigLayout("insets 0, gap 10"));
        Boton imp = new Boton("Imprimir", "imprimir", Boton.Tipo.CONTORNO, 44);
        imp.addActionListener(e -> Navegador.aviso("Enviado a la impresora", "Ticket de 80 mm · Caja 1", Navegador.TipoAviso.INFO));
        Boton mail = new Boton("Enviar", "correo", Boton.Tipo.CONTORNO, 44);
        mail.addActionListener(e -> Navegador.aviso("Factura enviada", "Se envió el PDF y el XML por correo.", Navegador.TipoAviso.EXITO));
        acc.add(imp); acc.add(mail);
        m.pieIzq.add(acc);
        Boton nueva = new Boton("Nueva venta", "carrito", Boton.Tipo.PRIMARIO);
        nueva.addActionListener(e -> Navegador.cerrar());
        m.pieDer.add(nueva);
        m.abrir();
    }


    public static void perfil() {
        ModalBase m = new ModalBase("Mi perfil", "Tus datos de acceso a Kiosko.", 560);
        JPanel cab = Ui.transparente(new MigLayout("insets 0, gap 0", "[]16[grow]", "[][]"));
        cab.add(Graficos.avatar("JP", 64, Paleta.AZUL_ACERO), "spany 2");
        cab.add(Ui.texto("José Pedro", Tipografia.semibold(18f), Paleta.CARBON), "wrap");
        cab.add(Insignia.suave("Cajero · Caja 1", Paleta.ACERO_SUAVE, Paleta.AZUL_ACERO));
        m.cuerpo.add(cab, "wrap, gapbottom 20");
        JPanel f = Ui.transparente(new MigLayout("insets 0, gap 16, wrap 2, fillx", "[grow,fill][grow,fill]"));
        f.add(Campo.texto("Nombre completo", "José Pedro Martínez", null));
        f.add(Campo.texto("Usuario", "jpedro", null));
        f.add(Campo.texto("Correo", "jpedro@kiosko.do", null).icono("correo"));
        f.add(Campo.texto("Teléfono", "809-555-0133", null).icono("telefono"));
        m.cuerpo.add(f, "growx, wrap");
        Bloque clave = new Bloque(new MigLayout("insets 12 14 12 14, gap 0, fillx", "[]12[grow][]", "[][]"), Paleta.GRIS_CLARO, 10);
        clave.add(new JLabel(Iconos.de("llave", 20, Paleta.AZUL_PETROLEO)), "spany 2");
        clave.add(Ui.texto("Contraseña", Tipografia.semibold(14f), Paleta.CARBON));
        Boton cambiar = new Boton("Cambiar", null, Boton.Tipo.CONTORNO_ACERO, 36);
        cambiar.addActionListener(e -> cambiarClave());
        clave.add(cambiar, "spany 2, wrap");
        clave.add(Ui.ayuda("Último cambio hace 42 días"));
        m.cuerpo.add(clave, "growx, gaptop 16");
        m.botonCancelar();
        m.botonPrincipal("Guardar", null, () -> { Navegador.cerrar(); Navegador.aviso("Perfil actualizado", null, Navegador.TipoAviso.EXITO); });
        m.abrir();
    }

    public static void cambiarClave() {
        ModalBase m = new ModalBase("Cambiar contraseña", "Usa al menos 8 caracteres con letras y números.", 460);
        m.cuerpo.add(Campo.clave("Contraseña actual", "••••••••"), "growx, wrap, gapbottom 14");
        m.cuerpo.add(Campo.clave("Nueva contraseña", "").ayuda("Fortaleza: buena"), "growx, wrap, gapbottom 14");
        m.cuerpo.add(Campo.clave("Repite la nueva contraseña", ""), "growx");
        m.botonCancelar();
        m.botonPrincipal("Actualizar", null, () -> { Navegador.cerrar(); Navegador.aviso("Contraseña actualizada", null, Navegador.TipoAviso.EXITO); });
        m.abrir();
    }

    public static void cambiarCaja() {
        ModalBase m = new ModalBase("Cambiar de caja", "El turno actual se mantiene abierto en Caja 1.", 520);
        String[][] cajas = {{"Caja 1 · Mostrador", "En uso por ti", "1"}, {"Caja 2 · Entrada", "Disponible", "0"}, {"Caja 3 · Despacho", "En uso por Ana Gómez", "2"}};
        ButtonGroup bg = new ButtonGroup();
        for (String[] c : cajas) {
            boolean actual = c[2].equals("1"), ocupada = c[2].equals("2");
            Bloque f = new Bloque(new MigLayout("insets 14 16 14 16, gap 0, fillx", "[]14[grow][]", "[][]"), actual ? new Color(0xF3F8F5) : Color.WHITE, 10).borde(actual ? Paleta.VERDE : Paleta.LINEA, actual ? 2f : 1f);
            f.add(Graficos.iconoEnRecuadro("caja", 38, 20, actual ? Paleta.VERDE_SUAVE : Paleta.GRIS_CLARO, actual ? Paleta.VERDE : Paleta.AZUL_PETROLEO, 8), "spany 2");
            f.add(Ui.texto(c[0], Tipografia.semibold(14f), ocupada ? Paleta.TEXTO_TENUE : Paleta.CARBON));
            JRadioButton r = new JRadioButton(); r.setOpaque(false); r.setSelected(actual); r.setEnabled(!ocupada); bg.add(r);
            f.add(r, "spany 2, wrap");
            f.add(Ui.texto(c[1], Tipografia.regular(12f), ocupada ? Paleta.COND_TEXTO : Paleta.TEXTO_SUAVE));
            m.cuerpo.add(f, "growx, wrap, gapbottom 10");
        }
        m.botonCancelar();
        m.botonPrincipal("Cambiar", "cambiar", () -> { Navegador.cerrar(); Navegador.aviso("Ahora estás en Caja 2", "Turno abierto a las 3:12 p. m.", Navegador.TipoAviso.EXITO); });
        m.abrir();
    }

    /** Cierre de turno y cuadre de caja. */
    public static void cerrarTurno() {
        ModalBase m = new ModalBase("Cerrar turno y cuadrar caja", "Caja 1 · José Pedro · desde 8:02 a. m.", 720);
        JPanel cols = Ui.transparente(new MigLayout("insets 0, gap 24, fillx", "[grow,fill][grow,fill]"));
        JPanel izq = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[grow,fill]"));
        izq.add(ModalBase.seccion("Resumen del turno"), "gapbottom 8");
        Bloque r = new Bloque(new MigLayout("insets 14 16 14 16, gap 8, wrap 2, fillx", "[grow][]"), Paleta.GRIS_CLARO, 10);
        String[][] filas = {{"Fondo inicial", DatosDemo.rd(2000)}, {"Ventas en efectivo", DatosDemo.rd(11240)}, {"Ventas con tarjeta", DatosDemo.rd(5312.60)}, {"Transferencias", DatosDemo.rd(1900)}, {"Notas de crédito", "− RD$ 75.00"}};
        for (String[] f : filas) { r.add(Ui.texto(f[0], Tipografia.regular(13f), Paleta.TEXTO_SUAVE)); r.add(Ui.texto(f[1], Tipografia.semibold(13f), Paleta.CARBON), "alignx right"); }
        r.add(Ui.separador(), "span 2, growx");
        r.add(Ui.texto("Efectivo esperado", Tipografia.semibold(14f), Paleta.CARBON)); r.add(Ui.texto(DatosDemo.rd(13165), Tipografia.bold(16f), Paleta.CARBON), "alignx right");
        izq.add(r);
        cols.add(izq, "aligny top");

        JPanel der = Ui.transparente(new MigLayout("insets 0, gap 10, wrap 2, fillx", "[grow,fill][grow,fill]"));
        der.add(ModalBase.seccion("Efectivo contado"), "span 2");
        String[][] den = {{"RD$ 2,000", "5"}, {"RD$ 1,000", "2"}, {"RD$ 500", "2"}, {"RD$ 200", "0"}, {"RD$ 100", "1"}, {"Monedas", "65.00"}};
        for (String[] d : den) der.add(Campo.texto(d[0], d[1], "0"));
        Bloque dif = new Bloque(new MigLayout("insets 10 14 10 14, gap 0, fillx", "[grow][]"), Paleta.OK_FONDO, 8).borde(Paleta.OK_BORDE);
        dif.add(Ui.texto("Contado " + DatosDemo.rd(13165) + " · Diferencia", Tipografia.semibold(13f), Paleta.OK_TEXTO));
        dif.add(Ui.texto("RD$ 0.00", Tipografia.bold(15f), Paleta.OK_TEXTO));
        der.add(dif, "span 2, growx, gaptop 4");
        cols.add(der, "aligny top");
        m.cuerpo.add(cols, "growx, wrap");
        m.cuerpo.add(Campo.texto("Observaciones", "", "Opcional"), "growx, gaptop 14");
        m.resumen("Facturas del turno", "64", Paleta.CARBON);
        m.botonCancelar();
        m.botonPrincipal("Cerrar turno", "candado", () -> { Navegador.cerrar(); Navegador.aviso("Turno cerrado", "Se generó el reporte de cuadre de Caja 1.", Navegador.TipoAviso.EXITO); });
        m.abrir();
    }

    public static void atajos() {
        ModalBase m = new ModalBase("Atajos de teclado", "Trabaja más rápido sin usar el ratón.", 560, Graficos.iconoEnRecuadro("teclado", 44, 22, Paleta.ACERO_SUAVE, Paleta.AZUL_ACERO, 10));
        String[][] a = {{"F1", "Ver esta ayuda"}, {"F2", "Ir a Ventas"}, {"F3", "Facturar la venta actual"}, {"F4", "Cambiar cliente de la venta"}, {"F5", "Ir a Inicio"}, {"F6", "Ir a Productos"}, {"F7", "Ir a Clientes"}, {"F8", "Ir a Comprobantes"}, {"F9", "Ir a Reportes"}, {"Esc", "Cerrar ventana o menú"}};
        JPanel g = Ui.transparente(new MigLayout("insets 0, gap 10 14, wrap 2, fillx", "[grow,fill][grow,fill]"));
        for (String[] x : a) {
            JPanel f = Ui.transparente(new MigLayout("insets 0, gap 10"));
            f.add(Insignia.contorno(x[0], Paleta.CARBON), "w 40!");
            f.add(Ui.texto(x[1], Tipografia.regular(14f), Paleta.CARBON));
            g.add(f);
        }
        m.cuerpo.add(g, "growx");
        m.botonPrincipal("Entendido", null, Navegador::cerrar);
        m.abrir();
    }

    public static void ayuda() {
        ModalBase m = new ModalBase("Ayuda y soporte", "Estamos para ayudarte.", 560, Graficos.iconoEnRecuadro("ayuda", 44, 22, Paleta.ACERO_SUAVE, Paleta.AZUL_ACERO, 10));
        String[][] op = {{"archivo", "Guía de uso de Kiosko", "Ventas, inventario y comprobantes paso a paso"}, {"recibo", "Facturación electrónica DGII", "Tipos de e-CF, rechazos y notas de crédito"}, {"telefono", "Soporte técnico", "809-555-0100 · lunes a sábado, 8 a. m. – 8 p. m."}, {"correo", "Escríbenos", "soporte@kiosko.do"}};
        for (String[] o : op) {
            Bloque f = new Bloque(new MigLayout("insets 12 14 12 14, gap 0, fillx", "[]14[grow][]", "[][]"), Color.WHITE, 10).borde(Paleta.LINEA);
            f.setCursor(Ui.mano());
            f.add(Graficos.iconoEnRecuadro(o[0], 38, 20, Paleta.GRIS_CLARO, Paleta.AZUL_PETROLEO, 8), "spany 2");
            f.add(Ui.texto(o[1], Tipografia.semibold(14f), Paleta.CARBON));
            f.add(new JLabel(Iconos.de("derecha", 18, new Color(0x9AA8B6))), "spany 2, wrap");
            f.add(Ui.ayuda(o[2]));
            m.cuerpo.add(f, "growx, wrap, gapbottom 10");
        }
        m.resumen("Versión", "Kiosko 1.0.0", Paleta.CARBON);
        m.botonPrincipal("Cerrar", null, Navegador::cerrar);
        m.abrir();
    }

    public static void preferenciasNotificaciones() {
        ModalBase m = new ModalBase("Preferencias de notificaciones", "Elige qué avisos quieres recibir.", 520);
        String[][] p = {{"e-CF rechazados o condicionales", "Recomendado", "1"}, {"Lotes de e-CF aceptados", "Un resumen cada hora", "1"}, {"Stock bajo", "Cuando un producto llegue a su mínimo", "1"}, {"Secuencias e-NCF por agotarse", "Al llegar al 90 % del rango", "1"}, {"Apertura y cierre de turnos", "De todas las cajas", "0"}};
        for (String[] x : p) {
            JPanel f = Ui.transparente(new MigLayout("insets 10 0 10 0, gap 0, fillx", "[grow][]", "[][]"));
            f.add(Ui.texto(x[0], Tipografia.semibold(14f), Paleta.CARBON));
            f.add(new Interruptor(x[2].equals("1")), "spany 2, wrap");
            f.add(Ui.ayuda(x[1]));
            m.cuerpo.add(f, "growx, wrap");
            m.cuerpo.add(Ui.separador(), "growx, wrap");
        }
        m.botonCancelar();
        m.botonPrincipal("Guardar", null, () -> { Navegador.cerrar(); Navegador.aviso("Preferencias guardadas", null, Navegador.TipoAviso.EXITO); });
        m.abrir();
    }

    public static void ajustarStock(Producto pr) {
        ModalBase m = new ModalBase("Ajustar stock", pr.nombre() + " · existencia actual: " + pr.stock(), 520);
        JPanel cab = Ui.transparente(new MigLayout("insets 0, gap 14", "[][grow]"));
        cab.add(Graficos.fotoProducto(pr, 64, 64, 10));
        JPanel t = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1"));
        t.add(Ui.texto(pr.nombre(), Tipografia.semibold(16f), Paleta.CARBON));
        t.add(Ui.ayuda("Código " + pr.codigo() + " · Mínimo 10"), "gaptop 4");
        cab.add(t);
        m.cuerpo.add(cab, "wrap, gapbottom 18");
        m.cuerpo.add(ModalBase.seccion("Tipo de movimiento"), "wrap, gapbottom 8");
        m.cuerpo.add(new Segmentado(0, "Entrada", "Salida", "Conteo físico"), "growx, h 44!, wrap, gapbottom 14");
        JPanel f = Ui.transparente(new MigLayout("insets 0, gap 16, fillx", "[grow,fill][grow,fill]"));
        f.add(Campo.texto("Cantidad", "24", null).enfocado());
        f.add(Campo.lista("Motivo", "Compra a suplidor", "Devolución de cliente", "Producto dañado", "Vencido", "Corrección"));
        m.cuerpo.add(f, "growx, wrap");
        m.cuerpo.add(Campo.texto("Nota", "", "Opcional (n.º de factura del suplidor, etc.)"), "growx, gaptop 14");
        m.resumen("Nuevo stock", String.valueOf(pr.stock() + 24), Paleta.VERDE);
        m.botonCancelar();
        m.botonPrincipal("Aplicar ajuste", null, () -> { Navegador.cerrar(); Navegador.aviso("Stock actualizado", pr.nombre() + ": " + (pr.stock() + 24) + " unidades", Navegador.TipoAviso.EXITO); });
        m.abrir();
    }


    public static void generarCierre() {
        ModalBase m = new ModalBase("Generar cierre del día", "Consolida las 64 facturas de hoy en un cierre.", 560, Graficos.iconoEnRecuadro("candado", 44, 22, Paleta.VERDE_SUAVE, Paleta.VERDE, 10));
        Bloque b = new Bloque(new MigLayout("insets 14 16 14 16, gap 8, wrap 2, fillx", "[grow][]"), Paleta.GRIS_CLARO, 10);
        String[][] f = {{"Facturas incluidas", "64"}, {"Subtotal gravado", DatosDemo.rd(15838.30)}, {"ITBIS", DatosDemo.rd(2614.30)}, {"Notas de crédito", "1 · − RD$ 75.00"}};
        for (String[] x : f) { b.add(Ui.texto(x[0], Tipografia.regular(13f), Paleta.TEXTO_SUAVE)); b.add(Ui.texto(x[1], Tipografia.semibold(13f), Paleta.CARBON), "alignx right"); }
        b.add(Ui.separador(), "span 2, growx");
        b.add(Ui.texto("Total del día", Tipografia.semibold(14f), Paleta.CARBON)); b.add(Ui.texto(DatosDemo.rd(18452.60), Tipografia.bold(18f), Paleta.CARBON), "alignx right");
        m.cuerpo.add(b, "growx, wrap");
        Bloque av = new Bloque(new MigLayout("insets 10 14 10 14, gap 10", "[][grow]"), Paleta.COND_FONDO, 8).borde(Paleta.COND_BORDE);
        av.add(new JLabel(Iconos.de("alerta", 18, Paleta.COND_TEXTO)), "aligny top");
        av.add(Ui.parrafo("Hay 2 e-CF procesando y 1 rechazado. Puedes generar el cierre ahora; se actualizará cuando la DGII responda.", Tipografia.regular(12f), Paleta.COND_TEXTO, 400));
        m.cuerpo.add(av, "growx, gaptop 12");
        m.botonCancelar();
        m.botonPrincipal("Generar cierre", "ok", () -> { Navegador.cerrar(); Navegador.aviso("Cierre generado", "Cierre consolidado del 25/11/2026", Navegador.TipoAviso.EXITO); });
        m.abrir();
    }

    public static void agregarRango() {
        ModalBase m = new ModalBase("Agregar rango autorizado", "Registra la secuencia e-NCF aprobada por la DGII.", 560);
        JPanel f = Ui.transparente(new MigLayout("insets 0, gap 16, wrap 2, fillx", "[grow,fill][grow,fill]"));
        f.add(Campo.lista("Tipo de e-CF", "31 · Crédito fiscal", "32 · Consumo", "33 · Nota de débito", "34 · Nota de crédito"), "span 2");
        f.add(Campo.texto("Desde", "E320000005001", null));
        f.add(Campo.texto("Hasta", "E320000010000", null));
        f.add(Campo.texto("Fecha de vencimiento", "31/12/2028", null).icono("calendario"));
        f.add(Campo.texto("N.º de autorización", "DGII-2026-118734", null));
        m.cuerpo.add(f, "growx");
        m.resumen("Números en el rango", "5,000", Paleta.CARBON);
        m.botonCancelar();
        m.botonPrincipal("Agregar rango", "mas", () -> { Navegador.cerrar(); Navegador.aviso("Rango agregado", "e-CF 32 · 5,000 números hasta 31/12/2028", Navegador.TipoAviso.EXITO); });
        m.abrir();
    }

    public static void nuevoUsuario() {
        ModalBase m = new ModalBase("Nuevo usuario", "Crea un acceso para un empleado.", 640);
        JPanel f = Ui.transparente(new MigLayout("insets 0, gap 16, wrap 2, fillx", "[grow,fill][grow,fill]"));
        f.add(Campo.texto("Nombre completo", "", "Ej. Ana Gómez").requerido());
        f.add(Campo.texto("Usuario", "", "Ej. agomez").requerido());
        f.add(Campo.lista("Rol", "Cajero", "Supervisor", "Administrador"));
        f.add(Campo.lista("Caja asignada", "Caja 1 · Mostrador", "Caja 2 · Entrada", "Caja 3 · Despacho"));
        f.add(Campo.clave("Contraseña temporal", "").ayuda("Se pedirá cambiarla al primer inicio."), "span 2");
        m.cuerpo.add(f, "growx, wrap");
        m.cuerpo.add(ModalBase.seccion("Permisos"), "gaptop 16, wrap, gapbottom 8");
        JPanel p = Ui.transparente(new MigLayout("insets 0, gap 10 24, wrap 2"));
        String[][] perms = {{"Vender y facturar", "1"}, {"Anular ventas", "0"}, {"Emitir notas de crédito", "0"}, {"Editar productos y precios", "0"}, {"Ver reportes", "1"}, {"Cambiar ajustes", "0"}};
        for (String[] x : perms) { JCheckBox c = new JCheckBox(x[0], x[1].equals("1")); c.setOpaque(false); c.setFont(Tipografia.regular(14f)); p.add(c); }
        m.cuerpo.add(p);
        m.botonCancelar();
        m.botonPrincipal("Crear usuario", null, () -> { Navegador.cerrar(); Navegador.aviso("Usuario creado", null, Navegador.TipoAviso.EXITO); });
        m.abrir();
    }

    public static void reemplazarCertificado() {
        ModalBase m = new ModalBase("Certificado digital", "Firma los e-CF que se envían a la DGII.", 560);
        Bloque zona = new Bloque(new MigLayout("insets 28 20 28 20, gap 0, wrap 1, align center", "[center]"), Paleta.GRIS_CLARO, 12).borde(new Color(0xAFC1D3), 1.5f).discontinuo();
        zona.add(Graficos.iconoEnRecuadro("subir", 48, 24, Color.WHITE, Paleta.AZUL_ACERO, 24));
        zona.add(Ui.texto("Arrastra el archivo .p12 o haz clic para elegirlo", Tipografia.semibold(14f), Paleta.CARBON), "gaptop 12");
        zona.add(Ui.ayuda("Emitido por una entidad certificadora autorizada por INDOTEL"), "gaptop 4");
        zona.setCursor(Ui.mano());
        Ui.alClic(zona, () -> new JFileChooser().showOpenDialog(Navegador.marco()));
        m.cuerpo.add(zona, "growx, wrap");
        m.cuerpo.add(Campo.clave("Contraseña del certificado", ""), "growx, gaptop 16");
        m.botonCancelar();
        m.botonPrincipal("Instalar", "escudo", () -> { Navegador.cerrar(); Navegador.aviso("Certificado instalado", "Válido hasta 14/08/2027", Navegador.TipoAviso.EXITO); });
        m.abrir();
    }
}
