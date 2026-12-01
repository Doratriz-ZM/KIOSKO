package vista.marco;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Path2D;
import javax.swing.*;
import kiosko.vista.componentes.Ui;
import kiosko.vista.tema.Paleta;


public class Superposicion extends JComponent {

    public enum Modo { MODAL, LATERAL, MENU }

    private JComponent contenido;
    private Modo modo;
    private boolean cierraAlTocarFuera;
    private int menuDerecha, menuArriba, flechaX;
    private Runnable alCerrar;
    private float atenuado = 0f;
    private Timer anim;

    public Superposicion() {
        setLayout(null);
        setVisible(false);
        setOpaque(false);
        MouseAdapter ma = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                if (contenido != null && !contenido.getBounds().contains(e.getPoint()) && cierraAlTocarFuera) cerrar();
            }
        };
        addMouseListener(ma);
        addMouseMotionListener(new MouseMotionAdapter() {});
        addMouseWheelListener(e -> {});
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cerrar");
        getActionMap().put("cerrar", new AbstractAction() { @Override public void actionPerformed(ActionEvent e) { if (isVisible()) cerrar(); } });
        addComponentListener(new ComponentAdapter() { @Override public void componentResized(ComponentEvent e) { acomodar(); } });
    }

    public void modal(JComponent c, Runnable alCerrar) { mostrar(c, Modo.MODAL, false, alCerrar); }
    public void lateral(JComponent c, Runnable alCerrar) { mostrar(c, Modo.LATERAL, true, alCerrar); }


    public void menu(JComponent c, int xDerecha, int yArriba, int flechaX, Runnable alCerrar) {
        menuDerecha = xDerecha; menuArriba = yArriba; this.flechaX = flechaX;
        mostrar(c, Modo.MENU, true, alCerrar);
    }

    private void mostrar(JComponent c, Modo m, boolean tocarFuera, Runnable alCerrar) {
        if (contenido != null) { remove(contenido); if (this.alCerrar != null) this.alCerrar.run(); }
        contenido = c; modo = m; cierraAlTocarFuera = tocarFuera; this.alCerrar = alCerrar;
        add(c);
        acomodar();
        setVisible(true);
        atenuado = m == Modo.MENU ? 0f : 0f;
        if (anim != null) anim.stop();
        if (m != Modo.MENU) {
            anim = new Timer(15, e -> { atenuado = Math.min(1f, atenuado + 0.2f); repaint(); if (atenuado >= 1f) ((Timer) e.getSource()).stop(); });
            anim.start();
        }
        revalidate(); repaint();
        SwingUtilities.invokeLater(() -> {
            Component foco = buscarEnfocable(c);
            if (foco != null) foco.requestFocusInWindow();
        });
    }

    private Component buscarEnfocable(Container c) {
        for (Component k : c.getComponents()) {
            if (k instanceof JTextField && k.isEnabled() && ((JTextField) k).isEditable()) return k;
            if (k instanceof Container) { Component r = buscarEnfocable((Container) k); if (r != null) return r; }
        }
        return null;
    }

    public void cerrar() {
        if (contenido != null) remove(contenido);
        contenido = null;
        setVisible(false);
        Runnable r = alCerrar; alCerrar = null;
        if (r != null) r.run();
        repaint();
    }

    public boolean abierta() { return isVisible() && contenido != null; }

    private void acomodar() {
        if (contenido == null) return;
        Dimension p = contenido.getPreferredSize();
        int W = getWidth(), H = getHeight();
        switch (modo) {
            case MODAL: {
                int w = Math.min(p.width, W - 24), h = Math.min(p.height, H - 24);
                contenido.setBounds((W - w) / 2, (H - h) / 2, w, h);
                break;
            }
            case LATERAL: {
                int w = Math.min(p.width, W);
                contenido.setBounds(W - w, 0, w, H);
                break;
            }
            case MENU: {
                int h = Math.min(p.height, H - menuArriba - 8);
                contenido.setBounds(menuDerecha - p.width, menuArriba, p.width, h);
                break;
            }
        }
        contenido.revalidate();
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.aa(g);
        if (modo != Modo.MENU) {
            g2.setColor(Paleta.alfa(Paleta.AZUL_MARINO, 0.55f * atenuado));
            g2.fillRect(0, 0, getWidth(), getHeight());
        } else if (contenido != null) {
   
            int y = menuArriba + 18 - 8;
            Path2D f = new Path2D.Double(); f.moveTo(flechaX - 8, y + 9); f.lineTo(flechaX, y + 1); f.lineTo(flechaX + 8, y + 9); f.closePath();
            g2.setColor(Color.WHITE); g2.fill(f);
        }
        g2.dispose();
    }

    @Override protected void paintChildren(Graphics g) {
        super.paintChildren(g);
        if (modo == Modo.MENU && contenido != null) {
            Graphics2D g2 = Ui.aa(g);
            int y = menuArriba + 18 - 8;
            Path2D f = new Path2D.Double(); f.moveTo(flechaX - 8, y + 9); f.lineTo(flechaX, y + 1); f.lineTo(flechaX + 8, y + 9); f.closePath();
            g2.setColor(Color.WHITE); g2.fill(f);
            g2.dispose();
        }
    }
}
