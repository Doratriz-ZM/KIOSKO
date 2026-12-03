package vista.dialogos;

import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import vista.componentes.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import model.Producto;
import repository.AlmacenDatos;
import repository.AlmacenDatos.ComprobanteRegistro;
import repository.AlmacenDatos.EstadoDGII;
import repository.AlmacenDatos.Secuencia;
import vista.marco.Navegador;
import vista.tema.*;


public class MenuNotificaciones extends Tarjeta {

 
    public record Notificacion(String icono, String tipo, String titulo, String detalle, String hace, String accion, boolean noLeida) {
        public String clave() { return tipo + "|" + titulo + "|" + detalle; }
    }



    private static final java.util.Set<String> leidasGlobal = java.util.Collections.synchronizedSet(new java.util.HashSet<>());
    private static long silencioHasta;

    public static boolean sinLeer(Notificacion n) { return n.noLeida() && !leidasGlobal.contains(n.clave()); }
    public static boolean silenciado() { return System.currentTimeMillis() < silencioHasta; }



    private static final java.util.prefs.Preferences PREFS = java.util.prefs.Preferences.userRoot().node("kiosko/notificaciones");
    public static boolean activa(String clave) { return PREFS.getBoolean(clave, !clave.equals("turnos")); }
    public static void activar(String clave, boolean v) { PREFS.putBoolean(clave, v); }

    private final List<Notificacion> avisos = cargar();
    private final Runnable alCambiar;

    private final JPanel lista = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[grow,fill]"));
    private final JLabel nuevas = new JLabel();
    private boolean leidas;

    public MenuNotificaciones() { this(null); }

    public MenuNotificaciones(Runnable alCambiar) {
        super(new MigLayout("insets 0, gap 0, wrap 1, fill", "[412!]", "[][][grow,fill][]"), 12, 18, 0.30f, 10);
        this.alCambiar = alCambiar;
        recortar();
        JPanel cab = Ui.transparente(new MigLayout("insets 16 20 8 20, gap 8, fillx", "[][]push[]"));
        cab.add(Ui.texto("Notificaciones", Tipografia.semibold(17f), Paleta.CARBON));
        long nuevas = avisos.stream().filter(MenuNotificaciones::sinLeer).count();
        cab.add(Insignia.suave(nuevas == 1 ? "1 nueva" : nuevas + " nuevas", Paleta.ACERO_SUAVE, Paleta.AZUL_ACERO));
        JLabel marcar = Ui.enlace("Marcar todo como leído");
        marcar.setFont(Tipografia.semibold(12f));
        Ui.alClic(marcar, () -> {
            for (Notificacion n : avisos) leidasGlobal.add(n.clave());
            leidas = true; mostrar("Todas");
            if (this.alCambiar != null) this.alCambiar.run();
        });
        cab.add(marcar);
        add(cab);

        JPanel pestanas = new JPanel(new MigLayout("insets 0 20 0 20, gap 22")) {
            @Override protected void paintComponent(Graphics g) { g.setColor(Paleta.LINEA); g.fillRect(0, getHeight() - 1, getWidth(), 1); }
        };
        pestanas.setOpaque(false);
        String[] tabs = {"Todas", "e-CF", "Inventario", "Caja"};
        Pestana[] ps = new Pestana[tabs.length];
        for (int i = 0; i < tabs.length; i++) {
            Pestana p = new Pestana(tabs[i], i == 0); ps[i] = p;
            String t = tabs[i];
            Ui.alClic(p, () -> { for (Pestana x : ps) x.activa = x == p; pestanas.repaint(); mostrar(t); });
            pestanas.add(p);
        }
        add(pestanas, "growx");
        JScrollPane sp = new JScrollPane(lista);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);
        add(sp, "grow, hmax 480");

        JPanel pie = new JPanel(new MigLayout("insets 12 20 12 20, gap 8, fillx", "[][]push[]")) {
            @Override protected void paintComponent(Graphics g) { g.setColor(Paleta.LINEA); g.fillRect(0, 0, getWidth(), 1); }
        };
        pie.setOpaque(false);
        pie.add(new JLabel(Iconos.de("engranaje", 16, Paleta.TEXTO_SUAVE)));
        JLabel pref = Ui.texto("Preferencias de notificaciones", Tipografia.semibold(13f), Paleta.CARBON);
        Ui.alClic(pref, () -> { Navegador.cerrar(); Dialogos.preferenciasNotificaciones(); });
        pie.add(pref);
        JLabel silenciar = Ui.enlace("Silenciar 1 h");
        Ui.alClic(silenciar, () -> {
            silencioHasta = System.currentTimeMillis() + 3_600_000L;
            Navegador.cerrar();
            if (this.alCambiar != null) this.alCambiar.run();
            Navegador.aviso("Notificaciones silenciadas", "El punto de la campana se reactiva en 1 hora.", Navegador.TipoAviso.INFO);
        });
        pie.add(silenciar);
        add(pie, "growx");
        mostrar("Todas");
    }

    private void mostrar(String filtro) {
        lista.removeAll();
        List<Notificacion> ns = avisos.stream().filter(n -> filtro.equals("Todas") || n.tipo().equals(filtro)).collect(Collectors.toList());
        if (ns.isEmpty()) {
            JPanel v = Ui.transparente(new MigLayout("insets 36 20 36 20, wrap 1, align center", "[center]"));
            v.add(Graficos.iconoEnRecuadro("campana", 48, 22, Paleta.GRIS_CLARO, Paleta.TEXTO_TENUE, 24));
            v.add(Ui.texto("Sin notificaciones", Tipografia.semibold(14f), Paleta.CARBON), "gaptop 10");
            v.add(Ui.ayuda("Aquí verás los avisos de " + filtro + "."), "gaptop 2");
            lista.add(v);
        }
        for (Notificacion n : ns) lista.add(fila(n));
        lista.revalidate(); lista.repaint();
    }


    public static List<Notificacion> cargar() {
        List<Notificacion> l = new ArrayList<>();
        AlmacenDatos d = new AlmacenDatos();
        try {
            LocalDate hoy = LocalDate.now();
            List<ComprobanteRegistro> cs = d.listarComprobantes(hoy.minusDays(30), hoy.plusDays(1));
            for (ComprobanteRegistro c : cs) {
                if (!activa("ecf")) break;
                if (c.estado() == EstadoDGII.RECHAZADO)
                    l.add(new Notificacion("error", "e-CF", "e-CF rechazado por la DGII", c.numero() + " · " + c.clienteNombre(), Formato.fecha(c.fecha()), "Ver comprobante", true));
                else if (c.estado() == EstadoDGII.CONDICIONAL)
                    l.add(new Notificacion("alerta", "e-CF", "Aceptado condicional", c.numero() + " · " + c.clienteNombre(), Formato.fecha(c.fecha()), "Ver detalle", true));
            }
            for (Producto p : activa("stock") ? d.listarProductos() : List.<Producto>of()) {
                if (p.getStockDisponible() <= 0)
                    l.add(new Notificacion("paquete", "Inventario", "Agotado: " + p.getNombre(), "Sin unidades disponibles.", "Ahora", "Reponer", true));
                else if (AlmacenDatos.stockBajo(p))
                    l.add(new Notificacion("paquete", "Inventario", "Stock bajo: " + p.getNombre(), "Quedan " + p.getStockDisponible() + " unidades.", "Ahora", "Reponer", true));
            }
            for (Secuencia s : activa("secuencias") ? d.listarSecuencias() : List.<Secuencia>of()) {
                boolean vence = s.vence() != null && !s.vence().isAfter(hoy.plusDays(30));
                if (s.uso() >= 0.9 || vence)
                    l.add(new Notificacion("recibo", "e-CF", "Secuencia e-CF " + s.tipo() + (vence ? " por vencer" : " por agotarse"),
                        Formato.entero(s.maximo() - s.actual()) + " números disponibles" + (s.vence() != null ? " · vence " + Formato.fecha(s.vence()) : ""), "", "Ver ajustes", true));
            }
            long proc = cs.stream().filter(c -> c.estado() == EstadoDGII.PROCESANDO && c.fecha().equals(hoy)).count();
            model.Turno t = Service.Sesion.turno();
            if (t != null && activa("turnos"))
                l.add(new Notificacion("efectivo", "Caja", Service.Sesion.nombreCaja() + " · turno abierto", "Desde " + t.getApertura().toLocalTime().withNano(0) + " por " + t.getEmpleadoNombre(), "Hoy", "", false));
            if (proc > 0 && activa("lotes")) l.add(new Notificacion("reloj", "e-CF", proc + " e-CF procesando", "Esperando respuesta de la DGII.", "Hoy", "", false));
        } catch (SQLException e) {
            l.add(new Notificacion("error", "Caja", "Sin conexión a la base de datos", repository.ConexionBD.descripcion(), "Ahora", "", true));
        }
        return l;
    }

    private JComponent fila(Notificacion n) {
        boolean noLeida = sinLeer(n) && !leidas;
        Bloque f = new Bloque(new MigLayout("insets 14 20 14 20, gap 0", "[36!]12[grow]8[]", "[][][]"), noLeida ? Paleta.FILA_NO_LEIDA : Color.WHITE, 0);
        if (noLeida) f.barraIzquierda(Paleta.AZUL_ACERO);
        Color fondo, color;
        switch (n.icono()) {
            case "error": fondo = Paleta.ERR_FONDO; color = Paleta.ERR_TEXTO; break;
            case "alerta": case "paquete": fondo = Paleta.COND_FONDO; color = Paleta.COND_TEXTO; break;
            case "ok": fondo = Paleta.OK_FONDO; color = Paleta.OK_TEXTO; break;
            case "efectivo": case "reloj": fondo = Paleta.GRIS_CLARO; color = Paleta.TEXTO_SUAVE; break;
            default: fondo = Paleta.ACERO_SUAVE; color = Paleta.AZUL_ACERO;
        }
        f.add(Graficos.iconoEnRecuadro(n.icono(), 36, 20, fondo, color, 8), "spany 3, aligny top");
        f.add(Ui.texto(n.titulo(), noLeida ? Tipografia.semibold(14f) : Tipografia.regular(14f), Paleta.CARBON));
        f.add(Ui.texto(n.hace(), Tipografia.regular(11f), Paleta.TEXTO_TENUE), "aligny top, wrap");
        f.add(Ui.texto(n.detalle(), Tipografia.regular(12f), Paleta.TEXTO_SUAVE), "span 2, gaptop 3, wrap");
        if (!n.accion().isEmpty()) {
            JLabel a = Ui.enlace(n.accion()); a.setFont(Tipografia.semibold(12f));
            Ui.alClic(a, () -> {
                Navegador.cerrar();
                if (n.tipo().equals("Inventario")) Navegador.ir("Productos");
                else if (n.accion().equals("Ver ajustes")) Navegador.ir("Ajustes");
                else Navegador.ir("Comprobantes");
            });
            f.add(a, "span 2, gaptop 6");
        }
        JPanel env = new JPanel(new BorderLayout()) {
            @Override protected void paintChildren(Graphics g) { super.paintChildren(g); g.setColor(Paleta.LINEA); g.fillRect(0, getHeight() - 1, getWidth(), 1); }
        };
        env.setOpaque(false);
        env.add(f);
        return env;
    }

    private static final class Pestana extends JComponent {
        final String t; boolean activa;
        Pestana(String t, boolean a) { this.t = t; this.activa = a; setPreferredSize(new Dimension(getFontMetrics(Tipografia.semibold(13f)).stringWidth(t) + 2, 40)); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.aa(g);
            g2.setFont(activa ? Tipografia.semibold(13f) : Tipografia.regular(13f));
            g2.setColor(activa ? Paleta.CARBON : Paleta.TEXTO_SUAVE);
            g2.drawString(t, 0, 24);
            if (activa) { g2.setColor(Paleta.AZUL_ACERO); g2.fillRect(0, getHeight() - 2, getWidth(), 2); }
            g2.dispose();
        }
    }
}
