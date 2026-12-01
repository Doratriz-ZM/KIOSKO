package vista.dialogos;

import java.awt.*;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import kiosko.vista.componentes.*;
import kiosko.vista.datos.DatosDemo.Cliente;
import kiosko.vista.marco.Navegador;
import kiosko.vista.tema.*;

ublic class NuevoClienteDialogo extends ModalBase {

    private final JPanel validacion = Ui.transparente(new MigLayout("insets 0, fill"));

    public NuevoClienteDialogo(Cliente editar) {
        super(editar == null ? "Nuevo cliente" : "Editar cliente", "Valida el RNC o la cédula en la DGII antes de guardar.", 720);
        boolean e = editar != null;
        JPanel cols = Ui.transparente(new MigLayout("insets 0, gap 24, fillx", "[212!][grow,fill]", "[top]"));

        JPanel izq = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[212!]"));
        mostrarValidacion(true);
        izq.add(validacion, "growx, gapbottom 12");
        Bloque correo = new Bloque(new MigLayout("insets 14, gap 0, fillx", "[grow][]", "[][]"), Color.WHITE, 10).borde(Paleta.LINEA);
        correo.add(Ui.texto("Enviar e-CF por correo", Tipografia.semibold(13f), Paleta.CARBON));
        correo.add(new Interruptor(true), "spany 2, aligny top, wrap");
        correo.add(Ui.parrafo("El cliente recibe el PDF y el XML al facturar.", Tipografia.regular(12f), Paleta.TEXTO_SUAVE, 130), "gaptop 4");
        izq.add(correo, "growx");
        cols.add(izq);

        JPanel der = Ui.transparente(new MigLayout("insets 0, gap 16 14, wrap 2, fillx", "[grow,fill][grow,fill]"));
        der.add(seccion("Tipo de cliente"), "span 2, gapbottom -6");
        der.add(new Segmentado(0, "Empresa", "Persona física"), "span 2, h 44!, growx");
        Boton validar = new Boton("Validar", "ok", Boton.Tipo.SECUNDARIO);
        validar.addActionListener(ev -> { mostrarValidacion(true); Navegador.aviso("RNC válido en la DGII", "COLMADO EL BUEN PRECIO SRL", Navegador.TipoAviso.EXITO); });
        der.add(Campo.texto("RNC / Cédula", e ? editar.rnc() : "131-88420-5", "9 u 11 dígitos").requerido().enfocado().conBoton(validar), "span 2");
        der.add(Campo.texto("Nombre o razón social", e ? editar.nombre() : "Colmado El Buen Precio SRL", null).requerido(), "span 2");
        der.add(Campo.lista("Tipo de comprobante por defecto", "31 · Crédito fiscal", "32 · Consumo"), "span 2");
        der.add(Campo.texto("Teléfono", e ? editar.telefono() : "809-555-0185", "809-000-0000").icono("telefono"));
        der.add(Campo.texto("Correo", "info@buenprecio.do", "correo@empresa.do").icono("correo"));
        der.add(Campo.texto("Dirección", e ? editar.direccion() : "C/ Restauración #12, Santiago", "Calle, número, ciudad"), "span 2");
        cols.add(der);
        cuerpo.add(cols, "growx");

        botonCancelar();
        botonPrincipal(e ? "Guardar cambios" : "Guardar cliente", null, () -> { Navegador.cerrar(); Navegador.aviso("Cliente guardado", e ? editar.nombre() : "Colmado El Buen Precio SRL", Navegador.TipoAviso.EXITO); });
    }

    private void mostrarValidacion(boolean ok) {
        validacion.removeAll();
        Bloque v = new Bloque(new MigLayout("insets 16, gap 0, wrap 1, fillx", "[grow,fill]"), ok ? Paleta.OK_FONDO : Paleta.GRIS_CLARO, 12).borde(ok ? Paleta.OK_BORDE : Paleta.LINEA);
        v.add(Graficos.iconoEnRecuadro("escudo", 40, 22, Color.WHITE, ok ? Paleta.VERDE : Paleta.TEXTO_TENUE, 20));
        v.add(Ui.texto(ok ? "RNC válido en la DGII" : "Sin validar", Tipografia.semibold(14f), ok ? Paleta.OK_TEXTO : Paleta.TEXTO_SUAVE), "gaptop 12, gapbottom 6");
        String[][] d = {{"Razón social", "COLMADO EL BUEN PRECIO SRL"}, {"Estado", "Activo"}, {"Actividad", "Venta al por menor de alimentos"}, {"Régimen", "Ordinario"}};
        for (String[] x : d) {
            v.add(Ui.texto(x[0], Tipografia.regular(11f), new Color(0x3F7A57)), "gaptop 8");
            v.add(Ui.parrafo(x[1], Tipografia.semibold(12f), new Color(0x1F3F2C), 170));
        }
        validacion.add(v, "growx");
        validacion.revalidate();
    }
}
