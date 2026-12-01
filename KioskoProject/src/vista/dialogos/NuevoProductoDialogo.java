package vista.dialogos;

import java.awt.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import net.miginfocom.swing.MigLayout;
import model.Producto;
import repository.AlmacenDatos;
import vista.componentes.*;
import vista.marco.Navegador;
import vista.tema.*;

public class NuevoProductoDialogo extends ModalBase {

    private final JLabel conItbis = Ui.texto("", Tipografia.bold(17f), Paleta.CARBON);
    private final Campo precio;
    private final Segmentado itbis;

    public NuevoProductoDialogo(Producto editar) {
        super(editar == null ? "Nuevo producto" : "Editar producto",
              editar == null ? "Completa los datos para agregarlo al inventario y al punto de venta." : "Código " + editar.getCodigo() + " · los cambios se reflejan en Ventas al guardar.", 720);
        boolean e = editar != null;
        JPanel cols = Ui.transparente(new MigLayout("insets 0, gap 24, fillx", "[212!][grow,fill]", "[top]"));


        JPanel izq = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[212!]"));
        if (e) {
            JPanel fp = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[grow,fill]"));
            fp.add(Graficos.fotoProducto(editar, 212, 180, 12), "h 180!");
            fp.add(Ui.ayuda("Foto: recursos/productos/" + editar.getCodigo() + ".jpg"), "alignx center, gaptop 8");
            izq.add(fp, "gapbottom 16");
        } else {
            Bloque zona = new Bloque(new MigLayout("insets 0, gap 0, wrap 1, align center center", "[center]"), Paleta.GRIS_CLARO, 12).borde(new Color(0xAFC1D3), 1.5f).discontinuo();
            zona.add(Graficos.iconoEnRecuadro("imagen", 48, 24, Color.WHITE, Paleta.AZUL_ACERO, 24));
            zona.add(Ui.texto("Arrastra una foto o", Tipografia.semibold(13f), Paleta.CARBON), "gaptop 12");
            zona.add(Ui.texto("haz clic para subir", Tipografia.semibold(13f), Paleta.AZUL_ACERO));
            zona.add(Ui.texto("PNG o JPG · máx. 2 MB", Tipografia.regular(11f), Paleta.TEXTO_TENUE), "gaptop 12");
            zona.setCursor(Ui.mano());
            Ui.alClic(zona, () -> new JFileChooser().showOpenDialog(Navegador.marco()));
            izq.add(zona, "h 212!, growx, gapbottom 16");
        }
        Bloque disp = new Bloque(new MigLayout("insets 14, gap 0, fillx", "[grow][]", "[][]"), Color.WHITE, 10).borde(Paleta.LINEA);
        disp.add(Ui.texto("Disponible para venta", Tipografia.semibold(13f), Paleta.CARBON));
        disp.add(new Interruptor(!e || editar.getStockDisponible() > 0), "spany 2, wrap");
        disp.add(Ui.ayuda("Se muestra en Ventas"));
        izq.add(disp, "growx, gapbottom 12");
        Bloque nota = new Bloque(new MigLayout("insets 12 14 14 14, gap 6, wrap 2", "[][grow]"), Paleta.ACERO_SUAVE, 10);
        nota.add(new JLabel(Iconos.de("alerta", 16, Paleta.AZUL_ACERO)));
        nota.add(Ui.texto("Stock bajo", Tipografia.semibold(13f), Paleta.AZUL_ACERO));
        nota.add(Ui.parrafo("Recibirás un aviso cuando queden menos de " + AlmacenDatos.STOCK_MINIMO + " unidades.", Tipografia.regular(12f), Paleta.AZUL_ACERO, 170), "span 2");
        izq.add(nota, "growx");
        cols.add(izq);

        JPanel der = Ui.transparente(new MigLayout("insets 0, gap 16 14, wrap 2, fillx", "[grow,fill][grow,fill]"));
        Boton escanear = Boton.icono("escanear", Boton.Tipo.SECUNDARIO, 44, "Escanear código");
        der.add(Campo.texto("Código de barras", e ? editar.getCodigo() : "", "Escanea o escribe el código").requerido().conBoton(escanear), "span 2");
        der.add(Campo.texto("Descripción", e ? editar.getNombre() : "", "Nombre que verá el cajero").requerido(), "span 2");
        precio = Campo.texto("Precio de venta", e ? Formato.monto(editar.getPrecioVenta()).replace(",", "") : "", "0.00").prefijo("RD$").requerido().enfocado();
        der.add(precio);
        der.add(Campo.texto("Stock " + (e ? "actual" : "inicial"), e ? String.valueOf(editar.getStockDisponible()) : "", "0"));
        der.add(seccion("ITBIS"), "span 2, gaptop 4");
        itbis = new Segmentado(e && editar.getItbis() == 0 ? 1 : 0, "18 % · Gravado", "Exento");
        itbis.alCambiar(i -> calcular());
        der.add(itbis, "span 2, h 44!, growx");
        cols.add(der);
        cuerpo.add(cols, "growx");

        JPanel r = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1"));
        r.add(Ui.texto("Precio con ITBIS", Tipografia.regular(12f), Paleta.TEXTO_SUAVE));
        r.add(conItbis);
        pieIzq.add(r);
        precio.campoTexto().getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent ev) { calcular(); } public void removeUpdate(DocumentEvent ev) { calcular(); } public void changedUpdate(DocumentEvent ev) { calcular(); }
        });
        calcular();

        if (e) {
            Boton borrar = new Boton("Eliminar", "papelera", Boton.Tipo.PELIGRO);
            borrar.addActionListener(ev -> Dialogos.confirmar("¿Eliminar " + editar.getNombre() + "?", "El producto dejará de mostrarse en Ventas. Las facturas emitidas no cambian.", "Eliminar producto", true,
                () -> Navegador.aviso("Pendiente de conectar", "Eliminar productos corresponde a ProductoService.", Navegador.TipoAviso.INFO)));
            pieDer.add(borrar);
        }
        botonCancelar();
        botonPrincipal(e ? "Guardar cambios" : "Guardar producto", null, () -> {
            Navegador.cerrar();
            Navegador.aviso("Pendiente de conectar", "Guardar productos corresponde a ProductoService.", Navegador.TipoAviso.INFO);
        });
    }

    private void calcular() {
        double p;
        try { p = Double.parseDouble(precio.campoTexto().getText().replace(",", "").trim()); } catch (Exception ex) { p = 0; }
        conItbis.setText(Formato.rd(itbis.seleccion() == 0 ? p * 1.18 : p));
    }
}
