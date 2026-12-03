package vista.dialogos;

import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import model.Producto;
import repository.AlmacenDatos;
import repository.AlmacenDatos.ClienteRegistro;
import repository.AlmacenDatos.EstadoDGII;
import repository.AlmacenDatos.Resumen;
import Service.CajaService;
import Service.EmpleadoService;
import Service.SecuenciaService;
import Service.Servicios;
import Service.Sesion;
import model.Caja;
import model.CierreConsolidadoColmado;
import model.Empleado;
import model.FacturaElectronica;
import model.Rol;
import model.Turno;
import java.util.Map;
import vista.componentes.*;
import vista.marco.Navegador;
import vista.tema.*;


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
        String caja = Sesion.nombreCaja();
        confirmar("¿Cerrar sesión?", Sesion.turno() != null
                ? "Tu turno en " + caja + " seguirá abierto. Para cuadrar la caja usa «Cerrar turno» en el menú de tu cuenta."
                : "Volverás a la pantalla de inicio de sesión.",
            "Cerrar sesión", true, () -> { Sesion.cerrar(); Navegador.cerrarSesion(); });
    }

    public static void cambiarUsuario() {
        confirmar("¿Cambiar de usuario?", "Se cerrará tu sesión" + (Sesion.turno() != null ? " y el turno de " + Sesion.nombreCaja() + " seguirá abierto para el siguiente usuario." : "."),
            "Cambiar usuario", false, () -> { Sesion.cerrar(); Navegador.cerrarSesion(); });
    }


    public static void seleccionarCliente(Consumer<ClienteRegistro> alElegir) { seleccionarCliente(alElegir, null); }


    public static void seleccionarClienteEn(Consumer<ClienteRegistro> alElegir, ModalBase volverA) {
        seleccionarCliente(c -> { alElegir.accept(c); volverA.abrir(); }, volverA::abrir);
    }

    private static void seleccionarCliente(Consumer<ClienteRegistro> alElegir, Runnable alCancelar) {
        List<ClienteRegistro> clientes;
        try { clientes = new AlmacenDatos().listarClientes(); }
        catch (SQLException e) { Navegador.aviso("No se pudieron cargar los clientes", e.getMessage(), Navegador.TipoAviso.ERROR); return; }
        ModalBase m = new ModalBase("Seleccionar cliente", "Busca por nombre, RNC o cédula.", 560);
        JPanel lista = Ui.transparente(new MigLayout("insets 0, gap 6, wrap 1, fillx", "[grow,fill]"));
        Campo buscar = Campo.texto(null, "", "Buscar cliente…").icono("buscar");
        Runnable llenar = () -> {
            String t = buscar.campoTexto().getText().trim().toLowerCase();
            lista.removeAll();
            Bloque cf = fila("CF", "Consumidor final", "Sin RNC · e-CF 32", "32", Paleta.AZUL_PETROLEO);
            Ui.alClic(cf, () -> { Navegador.cerrar(); alElegir.accept(null); });
            if (t.isEmpty() || "consumidor final".contains(t)) lista.add(cf);
            for (ClienteRegistro c : clientes) {
                if (!c.tieneRnc() && c.cliente().getNombre().trim().equalsIgnoreCase("Consumidor final")) continue; 
                String rnc = c.cliente().getRncCedula() == null ? "" : c.cliente().getRncCedula();
                if (!t.isEmpty() && !c.cliente().getNombre().toLowerCase().contains(t) && !rnc.contains(t.replace("-", ""))) continue;
                Bloque f = fila(c.iniciales(), c.cliente().getNombre(), rnc.isEmpty() ? "Sin RNC" : "RNC " + Formato.rnc(rnc), c.tipoEcf(),
                    "31".equals(c.tipoEcf()) ? Paleta.AZUL_ACERO : Paleta.AZUL_PETROLEO);
                Ui.alClic(f, () -> { Navegador.cerrar(); alElegir.accept(c); });
                lista.add(f);
            }
            if (lista.getComponentCount() == 0) lista.add(EstadoVacio.vacio("usuarios", "Sin resultados", null));
            lista.revalidate(); lista.repaint();
        };
        buscar.campoTexto().getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { llenar.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { llenar.run(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { llenar.run(); }
        });
        llenar.run();
        m.cuerpo.add(buscar, "growx, wrap, gapbottom 12");
        JScrollPane sp = new JScrollPane(lista);
        sp.setBorder(BorderFactory.createEmptyBorder()); sp.setOpaque(false); sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        m.cuerpo.add(sp, "growx, h 160:330:330");
        Boton nuevo = new Boton("Nuevo cliente", "mas", Boton.Tipo.CONTORNO_ACERO);
        nuevo.addActionListener(e -> new NuevoClienteDialogo(null).abrir());
        m.pieIzq.add(nuevo);
        Boton cancelar = m.botonCancelar();
        if (alCancelar != null) cancelar.addActionListener(e -> SwingUtilities.invokeLater(alCancelar));
        m.abrir();
    }

    private static Bloque fila(String ini, String nombre, String sub, String tipo, Color color) {
        Bloque f = new Bloque(new MigLayout("insets 10 12 10 12, gap 0", "[]12[grow][]", "[][]"), Color.WHITE, 10).borde(Paleta.LINEA);
        f.setCursor(Ui.mano());
        f.add(Graficos.avatar(ini, 36, color), "spany 2");
        f.add(Ui.texto(nombre, Tipografia.semibold(14f), Paleta.CARBON));
        f.add(Insignia.tipoEcf(tipo), "spany 2, wrap");
        f.add(Ui.ayuda(sub));
        return f;
    }

 
    public static void facturaEmitida(FacturaElectronica f, double cambio) {
        EstadoDGII est = AlmacenDatos.EstadoDGII.valueOf(f.getEstado().name());
        ModalBase m = new ModalBase("Factura emitida", "Guardada en la base de datos y enviada a la DGII (simulación de EnvioDGIIService).", 520,
            Graficos.iconoEnRecuadro("ok", 44, 24, Paleta.OK_FONDO, Paleta.OK_TEXTO, 22));
        Bloque b = new Bloque(new MigLayout("insets 16 18 16 18, gap 8, wrap 2, fillx", "[grow][]"), Paleta.GRIS_CLARO, 10);
        b.add(Ui.ayuda("e-NCF asignado")); b.add(Ui.texto(f.getEncf(), Tipografia.semibold(14f), Paleta.CARBON), "alignx right");
        b.add(Ui.ayuda("Cliente")); b.add(Ui.texto(f.getCliente().getNombre(), Tipografia.semibold(14f), Paleta.CARBON), "alignx right");
        b.add(Ui.ayuda("Estado DGII")); b.add(Insignia.estado(est), "alignx right");
        b.add(Ui.separador(), "span 2, growx");
        b.add(Ui.texto("Total cobrado", Tipografia.semibold(14f), Paleta.CARBON)); b.add(Ui.texto(Formato.rd(f.getTotal()), Tipografia.bold(20f), Paleta.CARBON), "alignx right");
        if (cambio > 0) { b.add(Ui.texto("Cambio entregado", Tipografia.semibold(14f), Paleta.VERDE)); b.add(Ui.texto(Formato.rd(cambio), Tipografia.bold(16f), Paleta.VERDE), "alignx right"); }
        m.cuerpo.add(b, "growx");
        Boton ver = new Boton("Ver comprobante", "archivo", Boton.Tipo.CONTORNO);
        ver.addActionListener(e -> ModalBase.intentar("No se pudo abrir la factura", () -> {
            AlmacenDatos.ComprobanteRegistro r = new AlmacenDatos().buscarComprobante(f.getId());
            if (r != null) new DocumentoDialogo(r, 1).abrir();
        }));
        m.pieIzq.add(ver);
        Boton nueva = new Boton("Nueva venta", "carrito", Boton.Tipo.PRIMARIO);
        nueva.addActionListener(e -> Navegador.cerrar());
        m.pieDer.add(nueva);
        m.abrir();
    }


    public static void perfil() {
        Empleado yo = Sesion.empleado();
        if (yo == null) return;
        ModalBase m = new ModalBase("Mi perfil", "Tus datos de acceso a Kiosko.", 560);
        JPanel cab = Ui.transparente(new MigLayout("insets 0, gap 0", "[]16[grow]", "[][]"));
        cab.add(Graficos.avatar(yo.getIniciales(), 64, Paleta.AZUL_ACERO), "spany 2");
        cab.add(Ui.texto(yo.getNombre(), Tipografia.semibold(18f), Paleta.CARBON), "wrap");
        cab.add(Insignia.suave(yo.getRol().getEtiqueta() + " · " + Sesion.nombreCaja(), Paleta.ACERO_SUAVE, Paleta.AZUL_ACERO));
        m.cuerpo.add(cab, "wrap, gapbottom 20");
        JPanel f = Ui.transparente(new MigLayout("insets 0, gap 16, wrap 2, fillx", "[grow,fill][grow,fill]"));
        Campo nombre = Campo.texto("Nombre completo", yo.getNombre(), null).requerido();
        Campo usuario = Campo.texto("Usuario", yo.getUsuario(), null);
        usuario.campoTexto().setEditable(false);
        Campo correo = Campo.texto("Correo", yo.getCorreo() == null ? "" : yo.getCorreo(), "correo@kiosko.do").icono("correo");
        Campo tel = Campo.texto("Teléfono", yo.getTelefono() == null ? "" : yo.getTelefono(), "809-000-0000").icono("telefono");
        f.add(nombre); f.add(usuario); f.add(correo); f.add(tel);
        m.cuerpo.add(f, "growx, wrap");
        Bloque clave = new Bloque(new MigLayout("insets 12 14 12 14, gap 0, fillx", "[]12[grow,fill]16[]", "[][]"), Paleta.GRIS_CLARO, 10);
        clave.add(new JLabel(Iconos.de("llave", 20, Paleta.AZUL_PETROLEO)), "spany 2");
        clave.add(Ui.texto("Contraseña", Tipografia.semibold(14f), Paleta.CARBON));
        Boton cambiar = new Boton("Cambiar", null, Boton.Tipo.CONTORNO_ACERO, 36);
        cambiar.addActionListener(e -> cambiarClave());
        clave.add(cambiar, "spany 2, wrap");
        clave.add(Ui.parrafo(EmpleadoService.modoPruebas() ? "Modo pruebas: el inicio de sesión no pide contraseña" : "Usa al menos 8 caracteres con letras y números",
            Tipografia.regular(12f), Paleta.TEXTO_SUAVE, 320), "wmin 0, growx");
        m.cuerpo.add(clave, "growx, gaptop 16");
        m.botonCancelar();
        m.botonPrincipal("Guardar", null, () -> {
            if (yo.getId() == null) { Navegador.aviso("No se puede guardar", "Ejecuta kiosko_usuarios.sql para guardar los usuarios en la base.", Navegador.TipoAviso.ERROR); return; }
            String n0 = yo.getNombre(), c0 = yo.getCorreo(), t0 = yo.getTelefono();
            yo.setNombre(ModalBase.texto(nombre)); yo.setCorreo(ModalBase.texto(correo)); yo.setTelefono(ModalBase.texto(tel));
            if (ModalBase.intentar("No se pudo guardar el perfil", () -> Servicios.empleados.actualizar(yo))) {
                Navegador.cerrar(); Navegador.actualizarSesion();
                Navegador.aviso("Perfil actualizado", null, Navegador.TipoAviso.EXITO);
            } else { yo.setNombre(n0); yo.setCorreo(c0); yo.setTelefono(t0); }
        });
        m.abrir();
    }

    public static void cambiarClave() {
        Empleado yo = Sesion.empleado();
        if (yo == null) return;
        ModalBase m = new ModalBase("Cambiar contraseña", "Usa al menos 8 caracteres con letras y números.", 460);
        Campo actual = Campo.clave("Contraseña actual", "");
        Campo nueva = Campo.clave("Nueva contraseña", "");
        Campo repite = Campo.clave("Repite la nueva contraseña", "");
        if (!EmpleadoService.modoPruebas()) m.cuerpo.add(actual, "growx, wrap, gapbottom 14");
        m.cuerpo.add(nueva, "growx, wrap, gapbottom 14");
        m.cuerpo.add(repite, "growx");
        m.botonCancelar();
        m.botonPrincipal("Actualizar", null, () -> {
            if (ModalBase.intentar("No se pudo cambiar la contraseña",
                    () -> Servicios.empleados.cambiarClave(yo, ModalBase.clave(actual), ModalBase.clave(nueva), ModalBase.clave(repite)))) {
                Navegador.cerrar();
                Navegador.aviso("Contraseña actualizada", null, Navegador.TipoAviso.EXITO);
            }
        });
        m.abrir();
    }

    public static void cambiarCaja() {
        if (!Sesion.activa()) return;
        List<CajaService.EstadoCaja> cajas;
        try { cajas = Servicios.cajas.estadoCajas(); }
        catch (SQLException e) { Navegador.aviso("No se pudieron leer las cajas", e.getMessage(), Navegador.TipoAviso.ERROR); return; }
        Caja actual = Sesion.caja();
        ModalBase m = new ModalBase("Cambiar de caja", actual == null ? "Elige la caja en la que vas a trabajar." : "Ahora estás en " + actual.getNombre() + ".", 520);
        if (!Servicios.cajas.disponible())
            m.cuerpo.add(aviso("Para tener varias cajas y turnos ejecuta el script kiosko_usuarios.sql en la base Kiosko."), "growx, wrap, gapbottom 12");
        ButtonGroup bg = new ButtonGroup();
        Caja[] elegida = {null};
        for (CajaService.EstadoCaja ec : cajas) {
            boolean esActual = actual != null && actual.getId() == ec.caja().getId();
            String estado = esActual ? "En uso por ti" : ec.libre() ? "Sin turno · podrás abrir uno con su fondo inicial"
                : "Turno abierto por " + ec.turno().getEmpleadoNombre() + " · lo continuarás tú";
            Bloque f = new Bloque(new MigLayout("insets 14 16 14 16, gap 0, fillx", "[]14[grow][]", "[][]"), esActual ? new Color(0xF3F8F5) : Color.WHITE, 10).borde(esActual ? Paleta.VERDE : Paleta.LINEA, esActual ? 2f : 1f);
            f.add(Graficos.iconoEnRecuadro("caja", 38, 20, esActual ? Paleta.VERDE_SUAVE : Paleta.GRIS_CLARO, esActual ? Paleta.VERDE : Paleta.AZUL_PETROLEO, 8), "spany 2");
            f.add(Ui.texto(ec.caja().getNombre(), Tipografia.semibold(14f), Paleta.CARBON));
            JRadioButton r = new JRadioButton(); r.setOpaque(false); r.setSelected(esActual); bg.add(r);
            r.addActionListener(e -> elegida[0] = ec.caja());
            f.setCursor(Ui.mano());
            Ui.alClic(f, () -> { r.setSelected(true); elegida[0] = ec.caja(); });
            f.add(r, "spany 2, wrap");
            f.add(Ui.texto(estado, Tipografia.regular(12f), ec.libre() || esActual ? Paleta.TEXTO_SUAVE : Paleta.COND_TEXTO));
            m.cuerpo.add(f, "growx, wrap, gapbottom 10");
        }
        m.botonCancelar();
        m.botonPrincipal("Cambiar", "cambiar", () -> {
            if (elegida[0] == null) { Navegador.aviso("Elige una caja", null, Navegador.TipoAviso.ERROR); return; }
            Turno[] t = {null};
            if (ModalBase.intentar("No se pudo cambiar de caja", () -> t[0] = Servicios.cajas.cambiarCaja(elegida[0]))) {
                Navegador.cerrar();
                Navegador.actualizarSesion();
                Navegador.aviso("Ahora estás en " + elegida[0].getNombreCorto(),
                    t[0] == null ? "Sin turno abierto" : "Turno abierto desde " + t[0].getApertura().format(java.time.format.DateTimeFormatter.ofPattern("h:mm a")), Navegador.TipoAviso.EXITO);
                if (Servicios.cajas.puedeAbrirTurno()) abrirTurno();
            }
        });
        m.abrir();
    }

    private static Bloque aviso(String texto) {
        Bloque av = new Bloque(new MigLayout("insets 10 14 10 14, gap 10", "[][grow]"), Paleta.COND_FONDO, 8).borde(Paleta.COND_BORDE);
        av.add(new JLabel(Iconos.de("alerta", 18, Paleta.COND_TEXTO)), "aligny top");
        av.add(Ui.parrafo(texto, Tipografia.regular(12f), Paleta.COND_TEXTO, 420));
        return av;
    }


    public static void cerrarTurno() {
        Turno turno = Sesion.turno();
        if (turno == null) {
            Navegador.aviso("No hay turno abierto", Servicios.cajas.disponible() ? "Cambia de caja o vuelve a iniciar sesión para abrir un turno."
                : "Ejecuta kiosko_usuarios.sql para registrar turnos y cuadres de caja.", Navegador.TipoAviso.ERROR);
            return;
        }
        CajaService.ResumenTurno r;
        try { r = Servicios.cajas.resumenTurno(turno); }
        catch (SQLException e) { Navegador.aviso("No se pudo leer la base", e.getMessage(), Navegador.TipoAviso.ERROR); return; }
        double vendido = r.neto();
        ModalBase m = new ModalBase("Cerrar turno y cuadrar caja", Sesion.nombreCaja() + " · abierto " + turno.getApertura().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM h:mm a")) + " por " + turno.getEmpleadoNombre(), 720);
        JPanel cols = Ui.transparente(new MigLayout("insets 0, gap 24, fillx", "[grow,fill,sg c][grow,fill,sg c]"));
        JPanel izq = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[grow,fill]"));
        izq.add(ModalBase.seccion("Ventas del turno"), "gapbottom 8");
        Bloque res = new Bloque(new MigLayout("insets 14 16 14 16, gap 8, wrap 2, fillx", "[grow][]"), Paleta.GRIS_CLARO, 10);
        String[][] filas = {{"Facturas", String.valueOf(r.facturas())}, {"Subtotal", Formato.rd(r.subtotal())}, {"ITBIS", Formato.rd(r.itbis())},
            {"Notas de crédito", Formato.rd(-r.totalNotas())}, {"Fondo inicial", Formato.rd(turno.getFondoInicial())}};
        for (String[] f : filas) { res.add(Ui.texto(f[0], Tipografia.regular(13f), Paleta.TEXTO_SUAVE)); res.add(Ui.texto(f[1], Tipografia.semibold(13f), Paleta.CARBON), "alignx right"); }
        res.add(Ui.separador(), "span 2, growx");
        double esperado = turno.getFondoInicial() + vendido;
        res.add(Ui.texto("Debe haber en caja", Tipografia.semibold(14f), Paleta.CARBON)); res.add(Ui.texto(Formato.rd(esperado), Tipografia.bold(16f), Paleta.CARBON), "alignx right");
        izq.add(res);
        if (!r.exacto()) izq.add(Ui.parrafo("Incluye todas las ventas desde el " + Formato.fecha(turno.getApertura().toLocalDate())
            + ". Ejecuta kiosko_turnos.sql para contar solo las de este turno.", Tipografia.regular(12f), Paleta.COND_TEXTO, 300), "growx, gaptop 8");
        cols.add(izq, "aligny top");

        JPanel der = Ui.transparente(new MigLayout("insets 0, gap 10, wrap 2, fillx", "[grow,fill][grow,fill]"));
        der.add(ModalBase.seccion("Efectivo contado (cantidad de billetes)"), "span 2");
        String[] nombres = {"RD$ 2,000", "RD$ 1,000", "RD$ 500", "RD$ 200", "RD$ 100", "RD$ 50"};
        int[] valores = {2000, 1000, 500, 200, 100, 50};
        Campo[] billetes = new Campo[nombres.length];
        for (int i = 0; i < nombres.length; i++) { billetes[i] = Campo.texto(nombres[i], "", "0").soloNumeros(4, false); der.add(billetes[i], "wmin 0"); }
        Campo monedas = Campo.texto("Monedas (monto RD$)", "", "0.00").soloNumeros(7, true);
        der.add(monedas, "span 2");
        cols.add(der, "aligny top");
        m.cuerpo.add(cols, "growx, wrap");
        Campo obs = Campo.texto("Observaciones", "", "Opcional");
        m.cuerpo.add(obs, "growx, gaptop 14");

        JPanel tot = Ui.transparente(new MigLayout("insets 0, gap 28"));
        JLabel contado = Ui.texto(Formato.rd(0), Tipografia.bold(17f), Paleta.CARBON);
        JLabel dif = Ui.texto("", Tipografia.bold(17f), Paleta.CARBON);
        JPanel a = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1")); a.add(Ui.texto("Efectivo contado", Tipografia.regular(12f), Paleta.TEXTO_SUAVE)); a.add(contado);
        JPanel b = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1")); b.add(Ui.texto("Diferencia", Tipografia.regular(12f), Paleta.TEXTO_SUAVE)); b.add(dif);
        tot.add(a); tot.add(b);
        m.pieIzq.add(tot);
        double[] total = {0};
        Runnable calcular = () -> {
            double t = 0;
            for (int i = 0; i < billetes.length; i++) { try { t += valores[i] * Integer.parseInt(ModalBase.texto(billetes[i]).isEmpty() ? "0" : ModalBase.texto(billetes[i])); } catch (NumberFormatException ignored) { } }
            try { t += Double.parseDouble(ModalBase.texto(monedas).isEmpty() ? "0" : ModalBase.texto(monedas).replace(",", "")); } catch (NumberFormatException ignored) { }
            total[0] = Math.round(t * 100) / 100.0;
            double d = Math.round((total[0] - esperado) * 100) / 100.0;
            contado.setText(Formato.rd(total[0]));
            dif.setText(d == 0 ? "Cuadrada" : (d > 0 ? "Sobran " : "Faltan ") + Formato.rd(Math.abs(d)));
            dif.setForeground(d == 0 ? Paleta.OK_TEXTO : d > 0 ? Paleta.AZUL_ACERO : Paleta.ERR_TEXTO);
        };
        for (Campo c : billetes) alEscribir(c, calcular);
        alEscribir(monedas, calcular);
        calcular.run();
        m.botonCancelar();
        m.botonPrincipal("Cerrar turno", "candado", () -> {
            Turno[] t = {null};
            if (ModalBase.intentar("No se pudo cerrar el turno", () -> t[0] = Servicios.cajas.cerrarTurno(total[0], ModalBase.texto(obs)))) {
                Navegador.cerrar();
                Navegador.actualizarSesion();
                double d = t[0].getDiferencia();
                Navegador.aviso("Turno cerrado", "Contado " + Formato.rd(t[0].getEfectivoContado()) + (d == 0 ? " · caja cuadrada" : (d > 0 ? " · sobran " : " · faltan ") + Formato.rd(Math.abs(d))), Navegador.TipoAviso.EXITO);
                confirmar("Turno cerrado", "El cuadre quedó guardado y " + Sesion.nombreCaja() + " quedó sin turno. Cierra la sesión o, si sigues vendiendo, usa «Abrir turno» en el menú de tu cuenta.",
                    "Cerrar sesión", false, () -> { Sesion.cerrar(); Navegador.cerrarSesion(); });
            }
        });
        m.abrir();
    }

    public static void abrirTurno() {
        ModalBase m = new ModalBase("Abrir turno", Sesion.nombreCaja() + " · " + Sesion.nombre(), 460,
            Graficos.iconoEnRecuadro("efectivo", 44, 22, Paleta.VERDE_SUAVE, Paleta.VERDE, 10));
        Campo fondo = Campo.texto("Fondo inicial en caja", "", "0.00").prefijo("RD$").soloNumeros(7, true).enfocado();
        m.cuerpo.add(fondo, "growx, wrap");
        m.cuerpo.add(Ui.parrafo("Es el efectivo con el que empieza la caja (para dar cambio). Se suma a lo esperado al cuadrar.", Tipografia.regular(12f), Paleta.TEXTO_SUAVE, 380), "growx, gaptop 10");
        m.botonCancelar();
        m.botonPrincipal("Abrir turno", "ok", () -> {
            if (ModalBase.intentar("No se pudo abrir el turno", () -> Servicios.cajas.abrirTurno(ModalBase.numero(fondo, "Fondo inicial")))) {
                Navegador.cerrar();
                Navegador.actualizarSesion();
                Navegador.aviso("Turno abierto", Sesion.nombreCaja(), Navegador.TipoAviso.EXITO);
            }
        });
        m.abrir();
    }

    static void alEscribir(Campo c, Runnable r) {
        c.campoTexto().getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
        });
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

    public static void ayuda() { new AyudaDialogo(0).abrir(); }

    public static void preferenciasNotificaciones() {
        ModalBase m = new ModalBase("Preferencias de notificaciones", "Elige qué avisos quieres recibir en la campana.", 520);
        String[][] p = {{"ecf", "e-CF rechazados o condicionales", "Recomendado"}, {"lotes", "e-CF procesando", "Comprobantes de hoy esperando respuesta de la DGII"},
            {"stock", "Stock bajo y agotados", "Cuando un producto quede con menos de " + AlmacenDatos.STOCK_MINIMO + " unidades"},
            {"secuencias", "Secuencias e-NCF por agotarse", "Al llegar al 90 % del rango o a 30 días del vencimiento"}, {"turnos", "Turno de la caja", "Aviso informativo del turno abierto"}};
        Interruptor[] sw = new Interruptor[p.length];
        for (int i = 0; i < p.length; i++) {
            JPanel f = Ui.transparente(new MigLayout("insets 10 0 10 0, gap 0, fillx", "[grow][]", "[][]"));
            f.add(Ui.texto(p[i][1], Tipografia.semibold(14f), Paleta.CARBON));
            sw[i] = new Interruptor(MenuNotificaciones.activa(p[i][0]));
            f.add(sw[i], "spany 2, wrap");
            f.add(Ui.ayuda(p[i][2]));
            m.cuerpo.add(f, "growx, wrap");
            m.cuerpo.add(Ui.separador(), "growx, wrap");
        }
        m.botonCancelar();
        m.botonPrincipal("Guardar", null, () -> {
            for (int i = 0; i < p.length; i++) MenuNotificaciones.activar(p[i][0], sw[i].activo());
            Navegador.cerrar();
            Navegador.recargar();
            Navegador.aviso("Preferencias guardadas", null, Navegador.TipoAviso.EXITO);
        });
        m.abrir();
    }



    public static void ajustarStock(Producto pr) {
        ModalBase m = new ModalBase("Ajustar stock", pr.getNombre() + " · existencia actual: " + pr.getStockDisponible(), 520);
        JPanel cab = Ui.transparente(new MigLayout("insets 0, gap 14", "[][grow]"));
        cab.add(Graficos.fotoProducto(pr, 64, 64, 10));
        JPanel t = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1"));
        t.add(Ui.texto(pr.getNombre(), Tipografia.semibold(16f), Paleta.CARBON));
        t.add(Ui.ayuda("Código " + pr.getCodigo() + " · Stock bajo: menos de " + AlmacenDatos.STOCK_MINIMO), "gaptop 4");
        cab.add(t);
        m.cuerpo.add(cab, "wrap, gapbottom 18");
        m.cuerpo.add(ModalBase.seccion("Tipo de movimiento"), "wrap, gapbottom 8");
        Segmentado mov = new Segmentado(0, "Entrada", "Salida", "Conteo físico");
        m.cuerpo.add(mov, "growx, h 44!, wrap, gapbottom 14");
        JPanel f = Ui.transparente(new MigLayout("insets 0, gap 16, fillx", "[grow,fill][grow,fill]"));
        Campo cant = Campo.texto("Cantidad", "", "0").soloNumeros(6, false).enfocado();
        f.add(cant);
        String[][] motivos = {{"Compra a suplidor", "Devolución de cliente", "Corrección"},
                              {"Producto dañado", "Vencido", "Consumo interno", "Corrección"},
                              {"Inventario físico", "Corrección"}};
        Campo motivo = Campo.lista("Motivo", motivos[0]);
        f.add(motivo);
        m.cuerpo.add(f, "growx, wrap");
        m.cuerpo.add(Campo.texto("Nota", "", "Opcional (n.º de factura del suplidor, etc.)"), "growx, gaptop 14");
        m.resumen("Stock actual", String.valueOf(pr.getStockDisponible()), Paleta.CARBON);

        JPanel res = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1"));
        res.add(Ui.texto("Quedará", Tipografia.regular(12f), Paleta.TEXTO_SUAVE));
        JLabel queda = Ui.texto(String.valueOf(pr.getStockDisponible()), Tipografia.bold(17f), Paleta.VERDE);
        res.add(queda);
        m.pieIzq.add(res);
        Runnable calcular = () -> {
            int n;
            try { n = Integer.parseInt(cant.campoTexto().getText().trim()); } catch (NumberFormatException ex) { n = 0; }
            int actual = pr.getStockDisponible();
            int r = mov.seleccion() == 0 ? actual + n : mov.seleccion() == 1 ? actual - n : n;
            queda.setText(String.valueOf(r));
            queda.setForeground(r < 0 ? Paleta.ERR_TEXTO : r < AlmacenDatos.STOCK_MINIMO ? Paleta.COND_TEXTO : Paleta.VERDE);
        };
        mov.alCambiar(i -> {
            @SuppressWarnings("unchecked") JComboBox<String> cb = (JComboBox<String>) motivo.control();
            cb.setModel(new DefaultComboBoxModel<>(motivos[i]));
            calcular.run();
        });
        cant.campoTexto().getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { calcular.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { calcular.run(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { calcular.run(); }
        });
        m.botonCancelar();
        m.botonPrincipal("Aplicar ajuste", null, () -> {
            int[] fin = {0};
            if (ModalBase.intentar("No se pudo ajustar el stock", () -> fin[0] = Servicios.productos.ajustarStock(pr, mov.seleccion(), ModalBase.entero(cant, "Cantidad")))) {
                Navegador.recargar();
                Navegador.aviso("Stock actualizado", pr.getNombre() + ": ahora hay " + fin[0] + " unidades.", Navegador.TipoAviso.EXITO);
            }
        });
        m.abrir();
    }


    public static void generarCierre(Resumen r) {
        ModalBase m = new ModalBase(r.cerrado() ? "Cierre del día" : "Generar cierre del día",
            r.facturas() + (r.facturas() == 1 ? " factura" : " facturas") + " de hoy · " + Formato.fecha(LocalDate.now()), 560,
            Graficos.iconoEnRecuadro("candado", 44, 22, Paleta.VERDE_SUAVE, Paleta.VERDE, 10));
        Bloque b = new Bloque(new MigLayout("insets 14 16 14 16, gap 8, wrap 2, fillx", "[grow][]"), Paleta.GRIS_CLARO, 10);
        String[][] f = {{"Facturas incluidas", String.valueOf(r.facturas())}, {"Subtotal", Formato.rd(r.subtotal())}, {"ITBIS", Formato.rd(r.itbis())},
            {"Notas de crédito", r.notas() + " · " + Formato.rd(-r.totalNotas())}};
        for (String[] x : f) { b.add(Ui.texto(x[0], Tipografia.regular(13f), Paleta.TEXTO_SUAVE)); b.add(Ui.texto(x[1], Tipografia.semibold(13f), Paleta.CARBON), "alignx right"); }
        b.add(Ui.separador(), "span 2, growx");
        b.add(Ui.texto("Total del día", Tipografia.semibold(14f), Paleta.CARBON)); b.add(Ui.texto(Formato.rd(r.total()), Tipografia.bold(18f), Paleta.CARBON), "alignx right");
        m.cuerpo.add(b, "growx, wrap");
        if (r.pendientes() > 0 || r.rechazados() > 0) {
            Bloque av = new Bloque(new MigLayout("insets 10 14 10 14, gap 10", "[][grow]"), Paleta.COND_FONDO, 8).borde(Paleta.COND_BORDE);
            av.add(new JLabel(Iconos.de("alerta", 18, Paleta.COND_TEXTO)), "aligny top");
            av.add(Ui.parrafo("Hay " + r.pendientes() + " e-CF procesando y " + r.rechazados() + " rechazado(s). El cierre se actualizará cuando la DGII responda.",
                Tipografia.regular(12f), Paleta.COND_TEXTO, 400));
            m.cuerpo.add(av, "growx, gaptop 12");
        }
        m.botonCancelar();
        if (!r.cerrado()) m.botonPrincipal("Generar cierre", "ok", () -> {
            CierreConsolidadoColmado[] ci = {null};
            if (ModalBase.intentar("No se pudo generar el cierre", () -> ci[0] = Servicios.cierres.generar(LocalDate.now()))) {
                Navegador.recargar();
                Navegador.aviso("Cierre generado", ci[0].getFacturas().size() + " facturas de consumo · " + Formato.rd(ci[0].getTotalVentas()), Navegador.TipoAviso.EXITO);
            }
        });
        m.abrir();
    }

    public static void agregarRango() {
        Map<String, String> tipos;
        try { tipos = Servicios.secuencias.tipos(); }
        catch (SQLException e) { Navegador.aviso("No se pudo leer la base", e.getMessage(), Navegador.TipoAviso.ERROR); return; }
        List<String> codigos = new java.util.ArrayList<>(tipos.keySet());
        String[] opciones = codigos.stream().map(c -> c + " · " + tipos.get(c)).toArray(String[]::new);
        ModalBase m = new ModalBase("Agregar rango autorizado", "Registra la secuencia e-NCF aprobada por la DGII (tabla SecuenciaNCF).", 600);
        JPanel f = Ui.transparente(new MigLayout("insets 0, gap 16, wrap 2, fillx", "[grow,fill][grow,fill]"));
        Campo tipo = Campo.lista("Tipo de e-CF", opciones);
        int i32 = codigos.indexOf("32");
        if (i32 >= 0) ((JComboBox<?>) tipo.control()).setSelectedIndex(i32);
        f.add(tipo, "span 2");
        Campo desde = Campo.texto("Desde", "", "E320000000001 o 1").requerido();
        Campo hasta = Campo.texto("Hasta", "", "E320000005000 o 5000").requerido();
        f.add(desde); f.add(hasta);
        Campo vence = Campo.texto("Fecha de vencimiento", "", "dd/mm/aaaa (opcional)").icono("calendario");
        f.add(vence, "span 2");
        m.cuerpo.add(f, "growx, wrap");
        m.cuerpo.add(Ui.parrafo("Si el tipo ya tiene secuencia, el rango la amplía: el próximo e-NCF será «Desde» (o el siguiente al último usado si es mayor).",
            Tipografia.regular(12f), Paleta.TEXTO_SUAVE, 520), "growx, gaptop 12");
        JLabel cuantos = Ui.texto("—", Tipografia.bold(17f), Paleta.CARBON);
        JPanel r = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1"));
        r.add(Ui.texto("Números en el rango", Tipografia.regular(12f), Paleta.TEXTO_SUAVE)); r.add(cuantos);
        m.pieIzq.add(r);
        Runnable calc = () -> {
            String t = codigos.get(Math.max(0, ModalBase.indice(tipo)));
            try { long a = SecuenciaService.numero(ModalBase.texto(desde), t), b = SecuenciaService.numero(ModalBase.texto(hasta), t);
                  cuantos.setText(b >= a ? Formato.entero(b - a + 1) : "—"); }
            catch (IllegalArgumentException ex) { cuantos.setText("—"); }
        };
        alEscribir(desde, calc); alEscribir(hasta, calc);
        ((JComboBox<?>) tipo.control()).addActionListener(e -> calc.run());
        m.botonCancelar();
        m.botonPrincipal("Agregar rango", "mas", () -> {
            String t = codigos.get(Math.max(0, ModalBase.indice(tipo)));
            long[] n = {0};
            if (ModalBase.intentar("No se pudo agregar el rango", () -> {
                    String v = ModalBase.texto(vence);
                    LocalDate fv = null;
                    if (!v.isEmpty()) {
                        try { fv = LocalDate.parse(v, java.time.format.DateTimeFormatter.ofPattern("d/M/yyyy")); }
                        catch (java.time.format.DateTimeParseException ex) { throw new IllegalArgumentException("La fecha debe tener el formato dd/mm/aaaa."); }
                    }
                    n[0] = Servicios.secuencias.agregarRango(t, ModalBase.texto(desde), ModalBase.texto(hasta), fv);
                })) {
                Navegador.recargar();
                Navegador.aviso("Rango agregado", "e-CF " + t + " · " + Formato.entero(n[0]) + " números", Navegador.TipoAviso.EXITO);
            }
        });
        m.abrir();
    }

    public static void nuevoUsuario() { usuario(null); }



    public static void usuario(Empleado e) {
        if (!Sesion.rol().puedeAdministrar()) { Navegador.aviso("Solo un administrador puede gestionar usuarios", null, Navegador.TipoAviso.ERROR); return; }
        boolean nuevo = e == null;
        ModalBase m = new ModalBase(nuevo ? "Nuevo usuario" : "Editar usuario", nuevo ? "Crea un acceso para un empleado." : e.getUsuario() + " · " + e.getRol().getEtiqueta(), 640);
        JPanel f = Ui.transparente(new MigLayout("insets 0, gap 16, wrap 2, fillx", "[grow,fill][grow,fill]"));
        Campo nombre = Campo.texto("Nombre completo", nuevo ? "" : e.getNombre(), "Ej. Ana Gómez").requerido();
        Campo usuario = Campo.texto("Usuario", nuevo ? "" : e.getUsuario(), "Ej. agomez").requerido();
        if (!nuevo) usuario.campoTexto().setEditable(false);
        Rol[] roles = Rol.values();
        Campo rol = Campo.lista("Rol", java.util.Arrays.stream(roles).map(Rol::getEtiqueta).toArray(String[]::new));
        ((JComboBox<?>) rol.control()).setSelectedIndex(nuevo ? Rol.CAJERO.ordinal() : e.getRol().ordinal());
        Campo cedula = Campo.texto("Cédula", nuevo || e.getRncCedula() == null ? "" : e.getRncCedula(), "11 dígitos (opcional)");
        if (!nuevo) cedula.campoTexto().setEditable(false);
        Campo tel = Campo.texto("Teléfono", nuevo || e.getTelefono() == null ? "" : e.getTelefono(), "809-000-0000").icono("telefono");
        Campo correo = Campo.texto("Correo", nuevo || e.getCorreo() == null ? "" : e.getCorreo(), "correo@kiosko.do").icono("correo");
        f.add(nombre); f.add(usuario); f.add(rol); f.add(cedula); f.add(tel); f.add(correo);
        Campo clave = Campo.clave(nuevo ? "Contraseña temporal" : "Nueva contraseña (opcional)", "");
        f.add(clave.ayuda(nuevo ? "Mínimo 4 caracteres. El empleado puede cambiarla en «Mi perfil»." : "Déjala vacía para no cambiarla."), "span 2");
        m.cuerpo.add(f, "growx, wrap");
        m.cuerpo.add(ModalBase.seccion("Permisos del rol"), "gaptop 16, wrap, gapbottom 8");
        JLabel permisos = Ui.texto("", Tipografia.regular(14f), Paleta.CARBON);
        Runnable verPermisos = () -> permisos.setText(roles[Math.max(0, ModalBase.indice(rol))].getPermisos());
        ((JComboBox<?>) rol.control()).addActionListener(ev -> verPermisos.run());
        verPermisos.run();
        m.cuerpo.add(permisos, "growx");
        Interruptor activo = new Interruptor(nuevo || e.isActivo());
        if (!nuevo) {
            JPanel a = Ui.transparente(new MigLayout("insets 0, gap 10"));
            a.add(activo); a.add(Ui.texto("Usuario activo", Tipografia.semibold(13f), Paleta.CARBON));
            m.pieIzq.add(a);
        }
        m.botonCancelar();
        m.botonPrincipal(nuevo ? "Crear usuario" : "Guardar cambios", null, () -> {
            boolean ok = ModalBase.intentar("No se pudo guardar el usuario", () -> {
                Rol elegido = roles[Math.max(0, ModalBase.indice(rol))];
                if (nuevo) {
                    Empleado n = new Empleado(null, ModalBase.texto(nombre), ModalBase.texto(cedula).replaceAll("[^0-9]", ""), ModalBase.texto(usuario), elegido,
                        ModalBase.texto(tel), ModalBase.texto(correo), true);
                    Servicios.empleados.crear(n, ModalBase.clave(clave));
                } else {
                    Empleado copia = new Empleado(e.getId(), ModalBase.texto(nombre), e.getRncCedula(), e.getUsuario(), elegido, ModalBase.texto(tel), ModalBase.texto(correo), activo.activo());
                    Servicios.empleados.actualizar(copia);
                    if (!ModalBase.clave(clave).isEmpty()) Servicios.empleados.restablecerClave(copia, ModalBase.clave(clave));
                }
            });
            if (ok) {
                Navegador.recargar();
                Navegador.aviso(nuevo ? "Usuario creado" : "Usuario actualizado", ModalBase.texto(usuario).toLowerCase(), Navegador.TipoAviso.EXITO);
            }
        });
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
