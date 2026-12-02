package vista.dialogos;

import java.awt.*;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import model.Cliente;
import repository.AlmacenDatos.ClienteRegistro;
import vista.componentes.*;
import vista.marco.Navegador;
import vista.tema.*;

public class NuevoClienteDialogo extends ModalBase {

    private final JPanel validacion = Ui.transparente(new MigLayout("insets 0, fill"));
    private final Campo rnc;
    private boolean persona;
    private Interruptor enviarCorreo;

    public NuevoClienteDialogo(ClienteRegistro editar) {
        super(editar == null ? "Nuevo cliente" : "Editar cliente", "Revisa el RNC o la cédula antes de guardar.", 720);
        boolean e = editar != null;
        Cliente c = e ? editar.cliente() : null;
        JPanel cols = Ui.transparente(new MigLayout("insets 0, gap 24, fillx", "[212!][grow,fill]", "[top]"));

        JPanel izq = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[212!]"));
        izq.add(validacion, "growx, gapbottom 12");
        Bloque correo = new Bloque(new MigLayout("insets 14, gap 0, fillx", "[grow][]", "[][]"), Color.WHITE, 10).borde(Paleta.LINEA);
        correo.add(Ui.parrafo("Enviar e-CF por correo", Tipografia.semibold(13f), Paleta.CARBON, 120), "wmin 0");
        enviarCorreo = new Interruptor(c == null || c.getCorreo() != null);
        correo.add(enviarCorreo, "spany 2, aligny top, wrap");
        correo.add(Ui.parrafo("El cliente recibe el PDF y el XML al facturar.", Tipografia.regular(12f), Paleta.TEXTO_SUAVE, 130), "gaptop 4");
        izq.add(correo, "growx");
        cols.add(izq);

        JPanel der = Ui.transparente(new MigLayout("insets 0, gap 16 14, wrap 2, fillx", "[grow,fill][grow,fill]"));
        der.add(seccion("Tipo de cliente"), "span 2, gapbottom -6");
        persona = c != null && c.getRncCedula() != null && c.getRncCedula().length() == 11;
        Segmentado tipoCliente = new Segmentado(persona ? 1 : 0, "Empresa", "Persona física");
        der.add(tipoCliente, "span 2, h 44!, growx");
        Boton validar = new Boton("Validar", "ok", Boton.Tipo.SECUNDARIO);
        rnc = Campo.texto("RNC / Cédula", c != null && c.getRncCedula() != null ? c.getRncCedula() : "", "9 u 11 dígitos").requerido().enfocado();
        validar.addActionListener(ev -> mostrarValidacion(rnc.campoTexto().getText()));
        der.add(rnc.conBoton(validar), "span 2");
        Campo nombre = Campo.texto("Nombre o razón social", e ? c.getNombre() : "", "Nombre del cliente").requerido();
        der.add(nombre, "span 2");
        Campo tipo = Campo.lista("Tipo de comprobante por defecto", "31 · Crédito fiscal", "32 · Consumo");
        if (e) ((JComboBox<?>) tipo.control()).setSelectedIndex("31".equals(editar.tipoEcf()) ? 0 : 1);
        der.add(tipo, "span 2");
   
        tipoCliente.alCambiar(i -> {
            persona = i == 1;
            rnc.campoTexto().putClientProperty("JTextField.placeholderText", persona ? "Cédula · 11 dígitos" : "RNC · 9 dígitos");
            ((JComboBox<?>) tipo.control()).setSelectedIndex(persona ? 1 : 0);
            mostrarValidacion(rnc.campoTexto().getText());
            rnc.campoTexto().repaint();
        });
        rnc.campoTexto().putClientProperty("JTextField.placeholderText", persona ? "Cédula · 11 dígitos" : "RNC · 9 dígitos");
        rnc.campoTexto().getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent ev) { revisar(); }
            public void removeUpdate(javax.swing.event.DocumentEvent ev) { revisar(); }
            public void changedUpdate(javax.swing.event.DocumentEvent ev) { revisar(); }
            void revisar() { SwingUtilities.invokeLater(() -> mostrarValidacion(rnc.campoTexto().getText())); }
        });
        Campo telefono = Campo.texto("Teléfono", e && c.getTelefono() != null ? c.getTelefono() : "", "809-000-0000").icono("telefono");
        Campo correoTxt = Campo.texto("Correo", e && c.getCorreo() != null ? c.getCorreo() : "", "correo@empresa.do").icono("correo");
        Campo direccion = Campo.texto("Dirección", e && c.getDireccion() != null ? c.getDireccion() : "", "Calle, número, ciudad");
        der.add(telefono);
        der.add(correoTxt);
        der.add(direccion, "span 2");
        cols.add(der);
        cuerpo.add(cols, "growx");
        mostrarValidacion(rnc.campoTexto().getText());

        botonCancelar();
        botonPrincipal(e ? "Guardar cambios" : "Guardar cliente", null, () -> {
            String rncTxt = ModalBase.texto(rnc).replaceAll("[^0-9]", "");
            if (rncTxt.length() != (persona ? 11 : 9)) {
                Navegador.aviso(persona ? "Cédula incorrecta" : "RNC incorrecto", (persona ? "La cédula debe tener 11 dígitos." : "El RNC debe tener 9 dígitos."), Navegador.TipoAviso.ERROR);
                return;
            }
            if (!enviarCorreo.activo() && !ModalBase.texto(correoTxt).isEmpty()) correoTxt.campoTexto().setText("");
            Cliente nuevo = new Cliente(e ? c.getId() : null, ModalBase.texto(nombre), rncTxt, ModalBase.indice(tipo) == 0 ? "31" : "32",
                ModalBase.texto(direccion), ModalBase.texto(telefono), ModalBase.texto(correoTxt));
            if (ModalBase.intentar("No se pudo guardar el cliente", () -> {
                    if (e) Service.Servicios.clientes.actualizarCliente(nuevo); else Service.Servicios.clientes.registrarCliente(nuevo);
                })) {
                Navegador.recargar();
                Navegador.aviso(e ? "Cliente actualizado" : "Cliente registrado", nuevo.getNombre() + " · " + Formato.rnc(rncTxt), Navegador.TipoAviso.EXITO);
            }
        });
    }

    private void mostrarValidacion(String texto) {
        String d = texto == null ? "" : texto.replaceAll("[^0-9]", "");
        int esperado = persona ? 11 : 9;
        boolean vacio = d.isEmpty(), ok = d.length() == esperado;
        validacion.removeAll();
        Color fondo = vacio ? Paleta.GRIS_CLARO : ok ? Paleta.OK_FONDO : Paleta.ERR_FONDO;
        Color borde = vacio ? Paleta.LINEA : ok ? Paleta.OK_BORDE : Paleta.ERR_BORDE;
        Color color = vacio ? Paleta.TEXTO_SUAVE : ok ? Paleta.OK_TEXTO : Paleta.ERR_TEXTO;
        Bloque v = new Bloque(new MigLayout("insets 16, gap 0, wrap 1, fillx", "[grow,fill]"), fondo, 12).borde(borde);
        v.add(Graficos.iconoEnRecuadro(vacio ? "escudo" : ok ? "escudo" : "error", 40, 22, Color.WHITE, color, 20));
        v.add(Ui.texto(vacio ? "Sin validar" : ok ? (d.length() == 9 ? "Formato de RNC válido" : "Formato de cédula válido") : (persona ? "Cédula incorrecta" : "RNC incorrecto"),
            Tipografia.semibold(14f), color), "gaptop 12, gapbottom 6");
        v.add(Ui.parrafo(vacio ? (persona ? "Escribe la cédula (11 dígitos)." : "Escribe el RNC (9 dígitos).")
                       : ok ? Formato.rnc(d) + "<br>Formato correcto. Kiosko revisa que no esté repetido al guardar."
                            : (persona ? "La cédula" : "El RNC") + " debe tener " + esperado + " dígitos. Tiene " + d.length() + ".",
            Tipografia.regular(12f), color, 170));
        validacion.add(v, "growx");
        validacion.revalidate(); validacion.repaint();
    }
}
