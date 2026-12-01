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

    public NuevoClienteDialogo(ClienteRegistro editar) {
        super(editar == null ? "Nuevo cliente" : "Editar cliente", "Revisa el RNC o la cédula antes de guardar.", 720);
        boolean e = editar != null;
        Cliente c = e ? editar.cliente() : null;
        JPanel cols = Ui.transparente(new MigLayout("insets 0, gap 24, fillx", "[212!][grow,fill]", "[top]"));

        JPanel izq = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[212!]"));
        izq.add(validacion, "growx, gapbottom 12");
        Bloque correo = new Bloque(new MigLayout("insets 14, gap 0, fillx", "[grow][]", "[][]"), Color.WHITE, 10).borde(Paleta.LINEA);
        correo.add(Ui.parrafo("Enviar e-CF por correo", Tipografia.semibold(13f), Paleta.CARBON, 120), "wmin 0");
        correo.add(new Interruptor(c != null && c.getCorreo() != null), "spany 2, aligny top, wrap");
        correo.add(Ui.parrafo("El cliente recibe el PDF y el XML al facturar.", Tipografia.regular(12f), Paleta.TEXTO_SUAVE, 130), "gaptop 4");
        izq.add(correo, "growx");
        cols.add(izq);

        JPanel der = Ui.transparente(new MigLayout("insets 0, gap 16 14, wrap 2, fillx", "[grow,fill][grow,fill]"));
        der.add(seccion("Tipo de cliente"), "span 2, gapbottom -6");
        boolean persona = c != null && c.getRncCedula() != null && c.getRncCedula().length() == 11;
        der.add(new Segmentado(persona ? 1 : 0, "Empresa", "Persona física"), "span 2, h 44!, growx");
        Boton validar = new Boton("Validar", "ok", Boton.Tipo.SECUNDARIO);
        rnc = Campo.texto("RNC / Cédula", c != null && c.getRncCedula() != null ? c.getRncCedula() : "", "9 u 11 dígitos").requerido().enfocado();
        validar.addActionListener(ev -> mostrarValidacion(rnc.campoTexto().getText()));
        der.add(rnc.conBoton(validar), "span 2");
        der.add(Campo.texto("Nombre o razón social", e ? c.getNombre() : "", "Nombre del cliente").requerido(), "span 2");
        Campo tipo = Campo.lista("Tipo de comprobante por defecto", "31 · Crédito fiscal", "32 · Consumo");
        if (e) ((JComboBox<?>) tipo.control()).setSelectedIndex("31".equals(editar.tipoEcf()) ? 0 : 1);
        der.add(tipo, "span 2");
        der.add(Campo.texto("Teléfono", e && c.getTelefono() != null ? c.getTelefono() : "", "809-000-0000").icono("telefono"));
        der.add(Campo.texto("Correo", e && c.getCorreo() != null ? c.getCorreo() : "", "correo@empresa.do").icono("correo"));
        der.add(Campo.texto("Dirección", e && c.getDireccion() != null ? c.getDireccion() : "", "Calle, número, ciudad"), "span 2");
        cols.add(der);
        cuerpo.add(cols, "growx");
        mostrarValidacion(rnc.campoTexto().getText());

        botonCancelar();
        botonPrincipal(e ? "Guardar cambios" : "Guardar cliente", null, () -> {
            Navegador.cerrar();
            Navegador.aviso("Pendiente de conectar", "Guardar clientes corresponde a ClienteService.", Navegador.TipoAviso.INFO);
        });
    }

    private void mostrarValidacion(String texto) {
        String d = texto == null ? "" : texto.replaceAll("[^0-9]", "");
        boolean vacio = d.isEmpty(), ok = d.length() == 9 || d.length() == 11;
        validacion.removeAll();
        Color fondo = vacio ? Paleta.GRIS_CLARO : ok ? Paleta.OK_FONDO : Paleta.ERR_FONDO;
        Color borde = vacio ? Paleta.LINEA : ok ? Paleta.OK_BORDE : Paleta.ERR_BORDE;
        Color color = vacio ? Paleta.TEXTO_SUAVE : ok ? Paleta.OK_TEXTO : Paleta.ERR_TEXTO;
        Bloque v = new Bloque(new MigLayout("insets 16, gap 0, wrap 1, fillx", "[grow,fill]"), fondo, 12).borde(borde);
        v.add(Graficos.iconoEnRecuadro(vacio ? "escudo" : ok ? "escudo" : "error", 40, 22, Color.WHITE, color, 20));
        v.add(Ui.texto(vacio ? "Sin validar" : ok ? (d.length() == 9 ? "Formato de RNC válido" : "Formato de cédula válido") : "RNC o cédula incorrecto",
            Tipografia.semibold(14f), color), "gaptop 12, gapbottom 6");
        v.add(Ui.parrafo(vacio ? "Escribe el RNC (9 dígitos) o la cédula (11) y pulsa «Validar»."
                       : ok ? Formato.rnc(d) + "<br>La consulta a la DGII se hará al conectar ClienteService."
                            : "Debe tener 9 dígitos (RNC) u 11 (cédula). Tiene " + d.length() + ".",
            Tipografia.regular(12f), color, 170));
        validacion.add(v, "growx");
        validacion.revalidate(); validacion.repaint();
    }
}
