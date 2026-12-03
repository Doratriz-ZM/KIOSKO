package vista.paginas;

import java.awt.*;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import vista.componentes.*;
import vista.marco.Navegador;
import vista.tema.*;
import Service.EmpleadoService;
import Service.Servicios;
import Service.Sesion;
import model.Caja;
import model.Empleado;


public class LoginPagina extends JPanel {

    private static final java.util.prefs.Preferences PREFS = java.util.prefs.Preferences.userRoot().node("kiosko/login");

    private final Campo usuario = Campo.texto("Usuario", "", "Tu usuario").icono("usuario");
    private final Campo clave = Campo.clave("Contraseña", "").icono("candado");
    private final JComboBox<Caja> cajas = new JComboBox<>();
    private final JCheckBox recordar = new JCheckBox("Recordar usuario", true);
    private final JLabel error = Ui.texto(" ", Tipografia.semibold(12f), Paleta.ERR_TEXTO);
    private final JLabel modo = Ui.texto("", Tipografia.regular(12f), Paleta.AZUL_ACERO);

    public LoginPagina() {
        super(new MigLayout("insets 0, gap 0, fill", "[50%,fill][50%,fill]", "[fill]"));
        setBackground(Paleta.AZUL_MARINO);

        JPanel marca = new JPanel(new MigLayout("insets 64 64 64 64, gap 0, wrap 1, fillx", "[grow]", "[]push[][]24[]push"));
        marca.setBackground(Paleta.AZUL_PETROLEO);
        marca.add(Logos.componente(Logos.VERTICAL, 120));
        marca.add(Ui.parrafo("Vende, factura y valida tus e-CF en un solo lugar.", Tipografia.semibold(38f), Color.WHITE, 560));
        marca.add(Ui.parrafo("Punto de venta para colmados y kioscos con facturación electrónica DGII.", Tipografia.regular(16f), Paleta.MENU_TEXTO, 460), "gaptop 20");
        JPanel lista = Ui.transparente(new MigLayout("insets 0, gap 12, wrap 2"));
        String[][] puntos = {{"ok", "Facturas 31 y 32 validadas al instante"}, {"recibo", "Notas de crédito y cierre diario"}, {"grafica", "Reportes de ventas e inventario"}};
        for (String[] p : puntos) {
            lista.add(new JLabel(Iconos.de(p[0], 22, new Color(0x7FC79E))));
            lista.add(Ui.texto(p[1], Tipografia.semibold(15f), Color.WHITE));
        }
        marca.add(lista);
        add(marca);

        JPanel derecha = new JPanel(new MigLayout("insets 24, fill", "[center]", "[center]"));
        derecha.setBackground(Paleta.AZUL_MARINO);
        Tarjeta t = new Tarjeta(new MigLayout("insets 40 40 28 40, gap 0, wrap 1, fillx", "[320!]"), 16, 18, 0.35f, 10);
        t.add(Ui.texto("Iniciar sesión", Tipografia.semibold(24f), Paleta.CARBON));
        t.add(Ui.subtitulo("Accede con tu usuario de caja."), "gaptop 4, gapbottom 18");
        t.add(usuario, "growx, gapbottom 14");
        t.add(clave, "growx, gapbottom 14");
        cajas.setFont(Tipografia.regular(15f));
        cajas.putClientProperty(com.formdev.flatlaf.FlatClientProperties.STYLE, "arc:8; padding:4,10,4,6; buttonStyle:none; background:#FFFFFF");
        JPanel campoCaja = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[grow,fill]"));
        campoCaja.add(Ui.texto("Caja", Tipografia.semibold(13f), Paleta.CARBON), "gapbottom 6");
        campoCaja.add(cajas, "h 44!");
        t.add(campoCaja, "growx, gapbottom 14");
        JPanel fila = Ui.transparente(new MigLayout("insets 0, gap 0, fillx", "[]push[]"));
        recordar.setFont(Tipografia.regular(14f)); recordar.setOpaque(false);
        fila.add(recordar);
        JLabel olvido = Ui.enlace("¿Olvidaste tu clave?");
        Ui.alClic(olvido, () -> Navegador.aviso("Pide ayuda a un administrador", "Puede ponerte una contraseña nueva en Ajustes › Usuarios.", Navegador.TipoAviso.INFO));
        fila.add(olvido);
        t.add(fila, "growx, gapbottom 8");
        t.add(error, "growx, gapbottom 8");
        Boton entrar = new Boton("Entrar", null, Boton.Tipo.PRIMARIO, 52);
        entrar.addActionListener(e -> entrar());
        t.add(entrar, "growx, h 52!");
        t.add(modo, "alignx center, gaptop 12");
        t.add(Ui.texto("Versión 1.0 · Ambiente de certificación DGII", Tipografia.regular(12f), Paleta.TEXTO_SUAVE), "alignx center, gaptop 6");
        derecha.add(t);
        JScrollPane sp = new JScrollPane(derecha, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Paleta.AZUL_MARINO);
        add(sp);

        SwingUtilities.invokeLater(() -> { JRootPane rp = getRootPane(); if (rp != null) rp.setDefaultButton(entrar); });
    }

    /** Carga las cajas de la base y deja el formulario listo (se llama cada vez que se muestra el login). */
    public void preparar() {
        error.setText(" ");
        ((JPasswordField) clave.control()).setText("");
        usuario.campoTexto().setText(PREFS.get("usuario", "jpedro"));
        boolean pruebas = EmpleadoService.modoPruebas();
        modo.setText(pruebas ? "Modo pruebas: no se pide contraseña" : " ");
        DefaultComboBoxModel<Caja> m = new DefaultComboBoxModel<>();
        int sel = 0;
        try {
            java.util.List<Caja> l = Servicios.cajas.listarCajas();
            int ultima = PREFS.getInt("caja", -1);
            for (int i = 0; i < l.size(); i++) { m.addElement(l.get(i)); if (l.get(i).getId() == ultima) sel = i; }
        } catch (java.sql.SQLException e) {
            m.addElement(new Caja(0, "Caja 1 · Mostrador", true));
            error.setText("Sin conexión a la base de datos" + (pruebas ? " (puedes entrar en modo pruebas)" : ""));
        }
        cajas.setModel(m);
        if (m.getSize() > 0) cajas.setSelectedIndex(sel);
    }

    private void entrar() {
        error.setText(" ");
        try {
            Empleado e = Servicios.empleados.autenticar(usuario.campoTexto().getText(), new String(((JPasswordField) clave.control()).getPassword()));
            Caja c = (Caja) cajas.getSelectedItem();
            if (c == null) c = new Caja(0, "Caja 1 · Mostrador", true);
            Servicios.cajas.entrar(e, c);
            if (recordar.isSelected()) PREFS.put("usuario", e.getUsuario()); else PREFS.remove("usuario");
            PREFS.putInt("caja", c.getId());
            Navegador.entrar();
            Navegador.aviso("Bienvenido, " + e.getNombre(), c.getNombreCorto() + (Sesion.turno() != null ? " · turno abierto" : " · sin turno"), Navegador.TipoAviso.EXITO);
            if (Servicios.cajas.puedeAbrirTurno()) vista.dialogos.Dialogos.abrirTurno();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            error.setText(ex.getMessage());
        } catch (java.sql.SQLException ex) {
            error.setText("<html>" + ex.getMessage() + "</html>");
        }
    }
}