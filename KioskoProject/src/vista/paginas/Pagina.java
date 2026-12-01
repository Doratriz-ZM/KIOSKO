package vista.paginas;

import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import repository.AlmacenDatos;
import vista.componentes.*;
import vista.tema.*;


public abstract class Pagina extends JPanel {

   protected static final AlmacenDatos datos = new AlmacenDatos();

    private final String columnas, filas;

    protected Pagina(String columnas, String filas) {
        super(new MigLayout("insets 24 32 24 32, gap 16, fill", columnas, filas));
        this.columnas = columnas; this.filas = filas;
        setBackground(Paleta.GRIS_CLARO);
    }

    protected abstract String titulo();

    protected abstract void construir() throws SQLException;

    public final void recargar() {
        removeAll();
        setLayout(new MigLayout("insets 24 32 24 32, gap 16, fill", columnas, filas));
        try {
            construir();
        } catch (SQLException e) {
            removeAll();
            setLayout(new MigLayout("insets 24 32 24 32, gap 16, fill", "[grow,fill]", "[][grow,fill]"));
            add(cabecera(titulo(), null), "growx, wrap");
            Tarjeta t = new Tarjeta(new BorderLayout());
            t.add(EstadoVacio.errorBD(e, this::recargar));
            add(t, "grow");
            e.printStackTrace();
        }
        revalidate(); repaint();
    }

     protected JPanel cabecera(String titulo, String subtitulo, JComponent... acciones) {
        JPanel p = Ui.transparente(new MigLayout("insets 0, gap 12, fillx", "[grow]" + "[]".repeat(acciones.length)));
        JPanel t = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1"));
        t.add(Ui.titulo(titulo));
        if (subtitulo != null) t.add(Ui.subtitulo(subtitulo), "gaptop 4");
        p.add(t, "aligny top");
        for (JComponent a : acciones) p.add(a, "aligny top");
        return p;
    }

    protected static JScrollPane desplazable(JComponent c) {
        JPanel envoltura = new SeguirAncho();
        envoltura.add(c);
        JScrollPane sp = new JScrollPane(envoltura);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setPreferredSize(new Dimension(100, 100));
        sp.setMinimumSize(new Dimension(50, 50));
        return sp;
    }

    static final class SeguirAncho extends JPanel implements Scrollable {
        SeguirAncho() { super(new BorderLayout()); setOpaque(false); }
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height - 32; }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport && getParent().getHeight() > getPreferredSize().height;
        }
    }

    protected static JPanel filaValor(String etiqueta, String valor, Font fe, Font fv, Color ce, Color cv) {
        JPanel p = Ui.transparente(new MigLayout("insets 0, gap 0, fillx", "[]push[]"));
        p.add(Ui.texto(etiqueta, fe, ce));
        p.add(Ui.texto(valor, fv, cv));
        return p;
    }

    protected static JComponent vacio(String icono, String titulo, String detalle) {
        Tarjeta t = new Tarjeta(new BorderLayout());
        t.add(EstadoVacio.vacio(icono, titulo, detalle));
        return t;
    }

    protected static Campo buscador(String placeholder, String valor, java.util.function.Consumer<String> alCambiar) {
        Campo c = Campo.texto(null, valor, placeholder).icono("buscar");
        c.campoTexto().getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            void act() { alCambiar.accept(c.campoTexto().getText().trim().toLowerCase()); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { act(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { act(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { act(); }
        });
        return c;
    }
}
