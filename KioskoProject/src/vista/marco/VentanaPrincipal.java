package vista.marco;

import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import javax.swing.*;
import vista.paginas.*;
import vista.tema.Paleta;

public class VentanaPrincipal extends JFrame {

    private final CardLayout raiz = new CardLayout();
    private final JPanel contenedorRaiz = new JPanel(raiz);
    private final CardLayout cartas = new CardLayout();
    private final JPanel paginas = new JPanel(cartas);
    private final MenuLateral menu = new MenuLateral();
    private final Map<String, Supplier<JComponent>> fabricas = new HashMap<>();
    private final Map<String, JComponent> creadas = new HashMap<>();
    private final Superposicion capa = new Superposicion();
    private final Encabezado encabezado = new Encabezado();
    private final LoginPagina login = new LoginPagina();
    private String actual;

    public VentanaPrincipal() {
        super("Kiosko POS");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
      
        getRootPane().putClientProperty("JRootPane.titleBarBackground", Paleta.AZUL_MARINO);
        getRootPane().putClientProperty("JRootPane.titleBarForeground", Color.WHITE);
        ajustarAPantalla();
        setIconImages(IconoVentana.imagenes());

        fabricas.put("Inicio", InicioPagina::new);
        fabricas.put("Ventas", VentasPagina::new);
        fabricas.put("Productos", ProductosPagina::new);
        fabricas.put("Clientes", ClientesPagina::new);
        fabricas.put("Comprobantes", ComprobantesPagina::new);
        fabricas.put("Reportes", ReportesPagina::new);
        fabricas.put("Ajustes", AjustesPagina::new);

        JPanel app = new JPanel(new BorderLayout());
        app.add(encabezado, BorderLayout.NORTH);
        app.add(menu, BorderLayout.WEST);
        paginas.setBackground(Paleta.GRIS_CLARO);
        app.add(paginas, BorderLayout.CENTER);

        contenedorRaiz.add(login, "login");
        contenedorRaiz.add(app, "app");
        setContentPane(contenedorRaiz);

        JLayeredPane lp = getLayeredPane();
        lp.add(capa, JLayeredPane.MODAL_LAYER);
        lp.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { capa.setBounds(0, 0, lp.getWidth(), lp.getHeight()); }
        });
        Navegador.iniciar(this, capa, lp);
        login.preparar();
        instalarAtajos();
    }

 
    private void ajustarAPantalla() {
        Rectangle area = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int w = Math.min(1440, area.width), h = Math.min(900, area.height);
        setMinimumSize(new Dimension(Math.min(900, area.width), Math.min(540, area.height)));
        setSize(w, h);
        setLocationRelativeTo(null);
        if (area.width < 1366 || area.height < 800) setExtendedState(MAXIMIZED_BOTH);
    }

    void mostrarLogin() { encabezado.detener(); login.preparar(); raiz.show(contenedorRaiz, "login"); }
    void mostrarApp() { encabezado.actualizar(); raiz.show(contenedorRaiz, "app"); mostrarPagina("Inicio"); }
    void actualizarEncabezado() { encabezado.actualizar(); }
    void recargarActual() { if (actual != null) mostrarPagina(actual); encabezado.revisarAvisos(); }

    void mostrarPagina(String nombre) {
        if (!creadas.containsKey(nombre)) {
            JComponent c = fabricas.get(nombre).get();
            creadas.put(nombre, c);
            paginas.add(c, nombre);
        }
        JComponent c = creadas.get(nombre);
        if (c instanceof Pagina) ((Pagina) c).recargar();   
        cartas.show(paginas, nombre);
        menu.activar(nombre);
        actual = nombre;
    }

 
    public void abrir(String nombre) { encabezado.actualizar(); raiz.show(contenedorRaiz, "app"); mostrarPagina(nombre); }

    private void instalarAtajos() {
        JRootPane rp = getRootPane();
        String[][] at = {{"F2", "Ventas"}, {"F5", "Inicio"}, {"F6", "Productos"}, {"F7", "Clientes"}, {"F8", "Comprobantes"}, {"F9", "Reportes"}};
        for (String[] a : at) {
            rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(a[0]), a[1]);
            rp.getActionMap().put(a[1], new AbstractAction() { @Override public void actionPerformed(ActionEvent e) { Navegador.ir(a[1]); } });
        }
        rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("F1"), "atajos");
        rp.getActionMap().put("atajos", new AbstractAction() { @Override public void actionPerformed(ActionEvent e) { vista.dialogos.Dialogos.atajos(); } });
    }
}
