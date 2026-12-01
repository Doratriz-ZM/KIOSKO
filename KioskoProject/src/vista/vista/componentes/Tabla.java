package vista.componentes;

import java.awt.*;
import java.util.List;
import java.util.function.Function;
import javax.swing.*;
import javax.swing.table.*;
import net.miginfocom.swing.MigLayout;
import kiosko.vista.tema.Paleta;
import kiosko.vista.tema.Tipografia;


public class Tabla<T> extends JTable {

    public static final class Columna<T> {
        final String titulo; final int ancho; final int alineacion; final Function<T, Object> valor; boolean fuerte; Color color;
        public Columna(String titulo, int ancho, int alineacion, Function<T, Object> valor) { this.titulo = titulo; this.ancho = ancho; this.alineacion = alineacion; this.valor = valor; }
        public Columna<T> fuerte() { fuerte = true; return this; }
        public Columna<T> color(Color c) { color = c; return this; }
    }

    public static <T> Columna<T> col(String titulo, int ancho, Function<T, Object> valor) { return new Columna<>(titulo, ancho, SwingConstants.LEFT, valor); }
    public static <T> Columna<T> colDer(String titulo, int ancho, Function<T, Object> valor) { return new Columna<>(titulo, ancho, SwingConstants.RIGHT, valor); }

    private final List<Columna<T>> columnas;
    private final List<T> filas;

    public Tabla(List<Columna<T>> columnas, List<T> filas) {
        this.columnas = columnas; this.filas = filas;
        setModel(new AbstractTableModel() {
            @Override public int getRowCount() { return filas.size(); }
            @Override public int getColumnCount() { return columnas.size(); }
            @Override public String getColumnName(int c) { return columnas.get(c).titulo; }
            @Override public Object getValueAt(int r, int c) { return columnas.get(c).valor.apply(filas.get(r)); }
        });
        setRowHeight(52);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setGridColor(Paleta.LINEA);
        setIntercellSpacing(new Dimension(0, 1));
        setFillsViewportHeight(true);
        setBackground(Paleta.BLANCO);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setFocusable(false);
        setRowSelectionAllowed(true);
        getTableHeader().setReorderingAllowed(false);
        getTableHeader().setResizingAllowed(false);
        getTableHeader().setPreferredSize(new Dimension(10, 44));
        getTableHeader().setDefaultRenderer(new CabeceraRenderer());
        getTableHeader().setBackground(Paleta.GRIS_CLARO);
        CeldaRenderer cr = new CeldaRenderer();
        for (int i = 0; i < columnas.size(); i++) {
            TableColumn tc = getColumnModel().getColumn(i);
            tc.setPreferredWidth(columnas.get(i).ancho);
            tc.setCellRenderer(cr);
        }
    }

    public T filaSeleccionada() { int r = getSelectedRow(); return r < 0 ? null : filas.get(r); }

   public JComponent enTarjeta() {
        JScrollPane sp = new JScrollPane(this);
        sp.setPreferredSize(new Dimension(300, 200));
        sp.setMinimumSize(new Dimension(100, 100));
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Paleta.BLANCO);
        sp.setColumnHeader(new JViewport() { { setBackground(Paleta.GRIS_CLARO); } });
        sp.setColumnHeaderView(getTableHeader());
        Tarjeta t = new Tarjeta(new BorderLayout(), 12, 3, 0.08f, 1).recortar();
        t.add(sp);
        return t;
    }

    private final class CabeceraRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, false, false, r, c);
            l.setFont(Tipografia.semibold(12f));
            l.setForeground(Paleta.TEXTO_SUAVE);
            l.setBackground(Paleta.GRIS_CLARO);
            l.setOpaque(true);
            l.setHorizontalAlignment(columnas.get(c).alineacion);
            l.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
            return l;
        }
    }

    private final class CeldaRenderer implements TableCellRenderer {
        private final JLabel etiqueta = new JLabel();
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int r, int c) {
            Columna<T> col = columnas.get(c);
            Color fondo = sel ? Paleta.ACERO_SUAVE : Paleta.BLANCO;
            JComponent comp;
            if (v instanceof JComponent) {
                JPanel p = new JPanel(new MigLayout("insets 0 16 0 16, gap 8, aligny center" + (col.alineacion == SwingConstants.RIGHT ? ", alignx right" : "")));
                p.add((JComponent) v);
                comp = p;
            } else {
                etiqueta.setText(v == null ? "" : v.toString());
                etiqueta.setFont(col.fuerte ? Tipografia.semibold(14f) : Tipografia.regular(14f));
                etiqueta.setForeground(col.color != null ? col.color : Paleta.CARBON);
                etiqueta.setHorizontalAlignment(col.alineacion);
                etiqueta.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
                comp = etiqueta;
            }
            comp.setOpaque(true);
            comp.setBackground(fondo);
            if (sel && c == 0) {
                comp.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 3, 0, 0, Paleta.AZUL_ACERO),
                    comp.getBorder() == null ? BorderFactory.createEmptyBorder() : BorderFactory.createEmptyBorder(0, 13, 0, 16)));
                if (v instanceof JComponent) ((JPanel) comp).setBorder(BorderFactory.createMatteBorder(0, 3, 0, 0, Paleta.AZUL_ACERO));
            } else if (v instanceof JComponent) {
                comp.setBorder(null);
            }
            return comp;
        }
    }
}
