package vista.dialogos;

import java.awt.*;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import kiosko.vista.componentes.*;
import kiosko.vista.datos.DatosDemo;
import kiosko.vista.datos.DatosDemo.Producto;
import kiosko.vista.marco.Navegador;
import kiosko.vista.tema.*;

public class NuevoProductoDialogo extends ModalBase {

    public NuevoProductoDialogo(Producto editar) {
        super(editar == null ? "Nuevo producto" : "Editar producto",
              editar == null ? "Completa los datos para agregarlo al inventario y al punto de venta." : "Código " + editar.codigo() + " · los cambios se reflejan en Ventas al guardar.", 720);
        boolean e = editar != null;
        JPanel cols = Ui.transparente(new MigLayout("insets 0, gap 24, fillx", "[212!][grow,fill]", "[top]"));

        JPanel izq = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[212!]"));
        if (e) {
            JPanel fp = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[grow,fill]"));
            fp.add(Graficos.fotoProducto(editar, 212, 180, 12), "h 180!");
            JLabel cambiar = Ui.enlace("Cambiar foto");
            fp.add(cambiar, "alignx center, gaptop 8");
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
        disp.add(new Interruptor(true), "spany 2, wrap");
        disp.add(Ui.ayuda("Se muestra en Ventas"));
        izq.add(disp, "growx, gapbottom 12");
        Bloque nota = new Bloque(new MigLayout("insets 12 14 14 14, gap 6, wrap 2", "[][grow]"), Paleta.ACERO_SUAVE, 10);
        nota.add(new JLabel(Iconos.de("alerta", 16, Paleta.AZUL_ACERO)));
        nota.add(Ui.texto("Stock mínimo", Tipografia.semibold(13f), Paleta.AZUL_ACERO));
        nota.add(Ui.parrafo("Recibirás una notificación cuando el stock baje de este número.", Tipografia.regular(12f), Paleta.AZUL_ACERO, 170), "span 2");
        izq.add(nota, "growx");
        cols.add(izq);

        JPanel der = Ui.transparente(new MigLayout("insets 0, gap 16 14, wrap 2, fillx", "[grow,fill][grow,fill]"));
        Boton escanear = Boton.icono("escanear", Boton.Tipo.SECUNDARIO, 44, "Escanear código");
        der.add(Campo.texto("Código de barras", e ? editar.codigo() : "7501013", "Escanea o escribe el código").requerido().conBoton(escanear), "span 2");
        der.add(Campo.texto("Descripción", e ? editar.nombre() : "Chocolate en barra 100g", "Nombre que verá el cajero").requerido(), "span 2");
        Campo cat = Campo.lista("Categoría", "Despensa", "Bebidas", "Snacks", "Lácteos", "Panadería");
        if (e) ((JComboBox<?>) cat.control()).setSelectedItem(editar.categoria());
        der.add(cat);
        der.add(Campo.lista("Unidad de venta", "Unidad", "Libra", "Paquete", "Caja"));
        der.add(Campo.texto("Precio de venta", e ? String.format("%.2f", editar.precio()) : "95.00", "0.00").prefijo("RD$").requerido().enfocado());
        der.add(Campo.texto("Costo", e ? String.format("%.2f", editar.precio() * 0.74) : "70.00", "0.00").prefijo("RD$"));
        der.add(Campo.texto("Stock " + (e ? "actual" : "inicial"), e ? String.valueOf(editar.stock()) : "24", "0"));
        der.add(Campo.texto("Stock mínimo", e ? "10" : "6", "0"));
        der.add(seccion("ITBIS"), "span 2, gaptop 4");
        int sel = !e ? 0 : (editar.itbis() == 18 ? 0 : editar.itbis() == 16 ? 1 : 2);
        der.add(new Segmentado(sel, "18 %", "16 %", "Exento"), "span 2, h 44!, growx");
        cols.add(der);
        cuerpo.add(cols, "growx");

        double precio = e ? editar.precio() : 95, costo = precio * (e ? 0.74 : 70 / 95.0), tasa = e ? editar.itbis() : 18;
        resumen("Precio con ITBIS", DatosDemo.rd(precio * (1 + tasa / 100)), Paleta.CARBON);
        resumen("Margen", String.format("%.1f %%", (precio - costo) / precio * 100), Paleta.VERDE);
        if (e) {
            Boton borrar = new Boton("Eliminar", "papelera", Boton.Tipo.PELIGRO);
            borrar.addActionListener(ev -> Dialogos.confirmar("¿Eliminar " + editar.nombre() + "?", "El producto dejará de mostrarse en Ventas. Las facturas emitidas no cambian.", "Eliminar producto", true,
                () -> Navegador.aviso("Producto eliminado", editar.nombre(), Navegador.TipoAviso.INFO)));
            pieDer.add(borrar);
        }
        botonCancelar();
        botonPrincipal(e ? "Guardar cambios" : "Guardar producto", null, () -> {
            Navegador.cerrar();
            Navegador.aviso(e ? "Cambios guardados" : "Producto agregado", e ? editar.nombre() : "Chocolate en barra 100g · RD$ 95.00", Navegador.TipoAviso.EXITO);
        });
    }
}
