package vista.dialogos;

import java.awt.*;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import vista.componentes.*;
import vista.marco.Navegador;
import vista.tema.*;


public class ModalBase extends Tarjeta {

    protected final JPanel cuerpo;
    protected final JPanel pieIzq;
    protected final JPanel pieDer;
    private final int ancho;

    public ModalBase(String titulo, String subtitulo, int ancho) {
        this(titulo, subtitulo, ancho, null);
    }

    public ModalBase(String titulo, String subtitulo, int ancho, JComponent iconoTitulo) {
        super(new MigLayout("insets 0, gap 0, wrap 1, fill", "[grow,fill]", "[][grow,fill][]"), 16, 18, 0.30f, 10);
        this.ancho = ancho;

        JPanel cab = Ui.transparente(new MigLayout("insets 28 32 8 24, gap 0", iconoTitulo == null ? "[grow][]" : "[]14[grow][]"));
        if (iconoTitulo != null) cab.add(iconoTitulo, "spany 2, aligny top");
        cab.add(Ui.texto(titulo, Tipografia.semibold(22f), Paleta.CARBON), "growx");
        Boton cerrar = Boton.icono("cerrar", Boton.Tipo.SUAVE, 36, "Cerrar");
        cerrar.addActionListener(e -> Navegador.cerrar());
        cab.add(cerrar, "spany 2, aligny top, wrap");
        if (subtitulo != null) cab.add(Ui.texto(subtitulo, Tipografia.regular(14f), Paleta.TEXTO_SUAVE), "gaptop 4" + (iconoTitulo == null ? "" : ", skip 1"));
        add(cab, "hmin pref, wmin 0");

        cuerpo = Ui.transparente(new MigLayout("insets 16 32 24 32, gap 0, fillx", "[grow,fill]"));
     
        AnchoVista vista = new AnchoVista(cuerpo);
        JScrollPane sp = new JScrollPane(vista, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        add(sp, "hmin 80, wmin 0");

        JPanel pie = new JPanel(new MigLayout("insets 20 32 22 32, gap 12, fillx", "[grow][]")) {
            @Override protected void paintComponent(Graphics g) { g.setColor(Paleta.LINEA); g.fillRect(0, 0, getWidth(), 1); }
        };
        pie.setOpaque(false);
        pieIzq = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1"));
        pieDer = Ui.transparente(new MigLayout("insets 0, gap 12"));
        pie.add(pieIzq, "growx, wmin 0");
        pie.add(pieDer);
        add(pie, "hmin pref, wmin 0");
    }

    @Override public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(ancho + 36, d.height);
    }

    protected Boton botonCancelar() {
        Boton b = new Boton("Cancelar", Boton.Tipo.CONTORNO);
        b.addActionListener(e -> Navegador.cerrar());
        pieDer.add(b, "w 124!");
        return b;
    }

    protected Boton botonPrincipal(String texto, String icono, Runnable accion) {
        Boton b = new Boton(texto, icono, Boton.Tipo.PRIMARIO);
        b.addActionListener(e -> accion.run());
        pieDer.add(b, "wmin 140");
        return b;
    }


    protected void resumen(String etiqueta, String valor, Color color) {
        JPanel p = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1"));
        p.add(Ui.texto(etiqueta, Tipografia.regular(12f), Paleta.TEXTO_SUAVE));
        p.add(Ui.texto(valor, Tipografia.bold(17f), color));
        pieIzq.setLayout(new MigLayout("insets 0, gap 28"));
        pieIzq.add(p);
    }

    public void abrir() { Navegador.modal(this); }


    public interface Accion { void ejecutar() throws Exception; }


    public static boolean intentar(String tituloError, Accion a) {
        try { a.ejecutar(); return true; }
        catch (IllegalArgumentException | IllegalStateException e) { Navegador.aviso(tituloError, e.getMessage(), Navegador.TipoAviso.ERROR); }
        catch (java.sql.SQLException e) { Navegador.aviso(tituloError, e.getMessage(), Navegador.TipoAviso.ERROR); }
        catch (Exception e) { Navegador.aviso(tituloError, e.getMessage() == null ? e.toString() : e.getMessage(), Navegador.TipoAviso.ERROR); }
        return false;
    }

    public static String texto(Campo c) { return c.campoTexto().getText().trim(); }
    public static String clave(Campo c) { return new String(((JPasswordField) c.control()).getPassword()); }
    public static int indice(Campo c) { return ((JComboBox<?>) c.control()).getSelectedIndex(); }
    public static double numero(Campo c, String nombre) {
        String t = texto(c).replace(",", "").replace("RD$", "").trim();
        if (t.isEmpty()) return 0;
        try { return Double.parseDouble(t); } catch (NumberFormatException e) { throw new IllegalArgumentException(nombre + ": escribe un número válido."); }
    }
    public static int entero(Campo c, String nombre) {
        String t = texto(c).replace(",", "").trim();
        if (t.isEmpty()) return 0;
        try { return Integer.parseInt(t); } catch (NumberFormatException e) { throw new IllegalArgumentException(nombre + ": escribe un número entero."); }
    }



    static final class AnchoVista extends JPanel implements Scrollable {
        AnchoVista(JComponent c) { super(new BorderLayout()); setOpaque(false); add(c); }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return Math.max(16, r.height - 32); }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport && getParent().getHeight() > getPreferredSize().height;
        }
    }

    protected static JLabel seccion(String t) { return Ui.texto(t, Tipografia.semibold(13f), Paleta.TEXTO_SUAVE); }
}