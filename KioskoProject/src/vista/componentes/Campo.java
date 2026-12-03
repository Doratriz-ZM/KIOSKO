package vista.componentes;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.*;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import vista.tema.Iconos;
import vista.tema.Paleta;
import vista.tema.Tipografia;


public class Campo extends JPanel {
    private final JLabel etiqueta;
    private JComponent control;
    private JLabel ayuda;

    private Campo(String etiquetaTexto, boolean requerido) {
        super(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[grow,fill]"));
        setOpaque(false);
        if (etiquetaTexto != null) {
            String html = requerido ? "<html>" + etiquetaTexto + " <font color='#9E2F2F'>*</font></html>" : etiquetaTexto;
            etiqueta = Ui.texto(html, Tipografia.semibold(13f), Paleta.TEXTO_SUAVE);
            add(etiqueta, "gapbottom 6");
        } else etiqueta = null;
    }


    public static Campo texto(String etiqueta, String valor, String placeholder) {
        Campo c = new Campo(etiqueta, false);
        JTextField tf = new JTextField(valor);
        estilizar(tf);
        if (placeholder != null) tf.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        c.control = tf;
        c.add(tf, "h 44!");
        return c;
    }


    public static Campo clave(String etiqueta, String valor) {
        Campo c = new Campo(etiqueta, false);
        JPasswordField pf = new JPasswordField(valor);
        estilizar(pf);
        pf.putClientProperty(FlatClientProperties.STYLE, "showRevealButton:true");
        c.control = pf;
        c.add(pf, "h 44!");
        return c;
    }

    public static Campo lista(String etiqueta, String... opciones) {
        Campo c = new Campo(etiqueta, false);
        JComboBox<String> cb = new JComboBox<>(opciones);
        cb.setFont(Tipografia.regular(15f));
        cb.putClientProperty(FlatClientProperties.STYLE, "arc:8; padding:4,10,4,6; buttonStyle:none; background:#FFFFFF");
        c.control = cb;
        c.add(cb, "h 44!");
        return c;
    }

    public static void estilizar(JTextField tf) {
        tf.setFont(Tipografia.regular(15f));
        tf.putClientProperty(FlatClientProperties.STYLE, "arc:8; margin:2,12,2,12; background:#FFFFFF");
    }

    public Campo requerido() {
        if (etiqueta != null && !etiqueta.getText().startsWith("<html>"))
            etiqueta.setText("<html>" + etiqueta.getText() + " <font color='#9E2F2F'>*</font></html>");
        return this;
    }

    public Campo icono(String nombre) {
        if (control instanceof JTextField) ((JTextField) control).putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, new Relleno(Iconos.de(nombre, 20, Paleta.TEXTO_SUAVE), 6));
        else if (control instanceof JComboBox) {
            JComboBox<?> cb = (JComboBox<?>) control;
            Icon ic = Iconos.de(nombre, 20, Paleta.TEXTO_SUAVE);
            cb.setRenderer(new DefaultListCellRenderer() {
                @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                    JLabel lb = (JLabel) super.getListCellRendererComponent(l, v, i, s, f);
                    if (i < 0) { lb.setIcon(ic); lb.setIconTextGap(10); }
                    return lb;
                }
            });
        }
        return this;
    }


    public Campo prefijo(String p) {
        if (control instanceof JTextField) {
            JLabel l = Ui.texto(p, Tipografia.semibold(15f), Paleta.TEXTO_SUAVE);
            l.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 6));
            ((JTextField) control).putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_COMPONENT, l);
        }
        return this;
    }

 
    public Campo conBoton(JComponent boton) {
        remove(control);
        JPanel fila = Ui.transparente(new MigLayout("insets 0, gap 8", "[grow,fill][]"));
        fila.add(control, "h 44!");
        fila.add(boton, "h 44!");
        add(fila, "growx");
        return this;
    }

    public Campo ayuda(String texto) {
        ayuda = Ui.ayuda(texto);
        add(ayuda, "gaptop 6");
        return this;
    }

    public Campo error(String texto) {
        control.putClientProperty(FlatClientProperties.OUTLINE, FlatClientProperties.OUTLINE_ERROR);
        ayuda = Ui.texto(texto, Tipografia.regular(12f), Paleta.ERR_TEXTO);
        add(ayuda, "gaptop 6");
        return this;
    }


    public Campo oscuro() {
        control.putClientProperty(FlatClientProperties.STYLE, "arc:8; margin:2,12,2,12; background:#1B364D; foreground:#FFFFFF; "
            + "borderColor:#1B364D; focusedBorderColor:#2F5D8A; placeholderForeground:#9FB3C8; caretColor:#FFFFFF");
        if (control instanceof JTextField) {
            Object ic = ((JTextField) control).getClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON);
            if (ic instanceof Relleno) ((JTextField) control).putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, new Relleno(((Iconos.Icono) ((Relleno) ic).icono).conColor(new Color(0x9FB3C8)), 6));
        }
        return this;
    }

    public Campo enfocado() {
        control.putClientProperty(FlatClientProperties.STYLE, String.valueOf(control.getClientProperty(FlatClientProperties.STYLE)) + "; borderColor:#2F5D8A; borderWidth:2");
        return this;
    }


    static final class Relleno implements Icon {
        final Icon icono; final int izq;
        Relleno(Icon i, int izq) { this.icono = i; this.izq = izq; }
        public void paintIcon(Component c, Graphics g, int x, int y) { icono.paintIcon(c, g, x + izq, y); }
        public int getIconWidth() { return icono.getIconWidth() + izq; }
        public int getIconHeight() { return icono.getIconHeight(); }
    }

    public JComponent control() { return control; }
    public JTextField campoTexto() { return (JTextField) control; }

    public Campo soloNumeros(int maxDigitos, boolean decimales) {
        ((javax.swing.text.AbstractDocument) campoTexto().getDocument()).setDocumentFilter(new javax.swing.text.DocumentFilter() {
            private boolean valido(String t) {
                String patron = decimales ? "\\d{0," + maxDigitos + "}(\\.\\d{0,2})?" : "\\d{0," + maxDigitos + "}";
                return t.matches(patron);
            }
            @Override public void insertString(FilterBypass fb, int off, String s, javax.swing.text.AttributeSet a) throws javax.swing.text.BadLocationException {
                replace(fb, off, 0, s, a);
            }
            @Override public void replace(FilterBypass fb, int off, int len, String s, javax.swing.text.AttributeSet a) throws javax.swing.text.BadLocationException {
                String actual = fb.getDocument().getText(0, fb.getDocument().getLength());
                String nuevo = actual.substring(0, off) + (s == null ? "" : s.replace(",", "")) + actual.substring(off + len);
                if (valido(nuevo)) super.replace(fb, off, len, s == null ? null : s.replace(",", ""), a);
                else Toolkit.getDefaultToolkit().beep();
            }
        });
        return this;
    }
}
