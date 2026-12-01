package vista.componentes;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JComponent;
import javax.swing.Timer;
import kiosko.vista.tema.Paleta;


public class Interruptor extends JComponent {
    private boolean activo;
    private float pos;
    private Timer anim;

    public Interruptor(boolean activo) {
        this.activo = activo; this.pos = activo ? 1f : 0f;
        setPreferredSize(new Dimension(40, 24));
        setMinimumSize(new Dimension(40, 24));
        setCursor(Ui.mano());
        addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) { setActivo(!Interruptor.this.activo); } });
    }

    public boolean activo() { return activo; }

    public void setActivo(boolean a) {
        activo = a;
        if (anim != null) anim.stop();
        anim = new Timer(12, e -> {
            pos += activo ? 0.15f : -0.15f;
            if (pos <= 0f || pos >= 1f) { pos = Math.max(0f, Math.min(1f, pos)); ((Timer) e.getSource()).stop(); }
            repaint();
        });
        anim.start();
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.aa(g);
        int y = (getHeight() - 24) / 2;
        Color fondo = Boton.mezclar(new Color(0xC9D2DB), Paleta.VERDE, pos);
        Ui.rellenarRedondeado(g2, fondo, 0, y, 40, 24, 12);
        g2.setColor(Color.WHITE);
        g2.fillOval(Math.round(2 + 16 * pos), y + 2, 20, 20);
        g2.dispose();
    }
}
