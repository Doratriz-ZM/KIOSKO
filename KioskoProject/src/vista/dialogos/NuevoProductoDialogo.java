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
    private Campo codigo, descripcion, stock;
    private java.io.File foto;

    public NuevoProductoDialogo(Producto editar) {
        super(editar == null ? "Nuevo producto" : "Editar producto",
              editar == null ? "Completa los datos para agregarlo al inventario y al punto de venta." : "Código " + editar.getCodigo() + " · los cambios se reflejan en Ventas al guardar.", 720);
        boolean e = editar != null;
        JPanel cols = Ui.transparente(new MigLayout("insets 0, gap 24, fillx", "[212!][grow,fill]", "[top]"));


        JPanel izq = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[212!]"));
        if (e) {
            JPanel fp = Ui.transparente(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[grow,fill]"));
            JPanel marco = Ui.transparente(new BorderLayout());
            marco.add(Graficos.fotoProducto(editar, 212, 180, 12));
            marco.setCursor(Ui.mano());
            marco.setToolTipText("Cambiar foto");
            fp.add(marco, "h 180!");
            JLabel cambiar = Ui.enlace("Cambiar foto");
            JLabel elegida = Ui.texto(" ", Tipografia.regular(11f), Paleta.VERDE);
            Runnable elegir = () -> {
                java.io.File f = elegirFoto();
                if (f == null) return;
                foto = f;
                elegida.setText("✓ " + (f.getName().length() > 24 ? f.getName().substring(0, 23) + "…" : f.getName()));
                try {
                    java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(f);
                    if (img != null) {
                        double s = Math.max(212.0 / img.getWidth(), 180.0 / img.getHeight());
                        Image esc = img.getScaledInstance((int) Math.round(img.getWidth() * s), (int) Math.round(img.getHeight() * s), Image.SCALE_SMOOTH);
                        JLabel vista = new JLabel(new ImageIcon(esc));
                        marco.removeAll();
                        marco.add(vista);
                        marco.revalidate();
                        marco.repaint();
                    }
                } catch (java.io.IOException ignored) {
                }
            };
            Ui.alClic(marco, elegir);
            Ui.alClic(cambiar, elegir);
            fp.add(cambiar, "alignx center, gaptop 8");
            fp.add(elegida, "alignx center");
            izq.add(fp, "gapbottom 16");
        } else {
            Bloque zona = new Bloque(new MigLayout("insets 0, gap 0, wrap 1, align center center", "[center]"), Paleta.GRIS_CLARO, 12).borde(new Color(0xAFC1D3), 1.5f).discontinuo();
            zona.add(Graficos.iconoEnRecuadro("imagen", 48, 24, Color.WHITE, Paleta.AZUL_ACERO, 24));
            zona.add(Ui.texto("Arrastra una foto o", Tipografia.semibold(13f), Paleta.CARBON), "gaptop 12");
            zona.add(Ui.texto("haz clic para subir", Tipografia.semibold(13f), Paleta.AZUL_ACERO));
            zona.add(Ui.texto("PNG o JPG · máx. 2 MB", Tipografia.regular(11f), Paleta.TEXTO_TENUE), "gaptop 12");
            zona.setCursor(Ui.mano());
            JLabel elegida = Ui.texto(" ", Tipografia.regular(11f), Paleta.VERDE);
            zona.add(elegida, "gaptop 4");
            Ui.alClic(zona, () -> {
                java.io.File f = elegirFoto();
                if (f == null) return;
                foto = f;
                elegida.setText("✓ " + (f.getName().length() > 24 ? f.getName().substring(0, 23) + "…" : f.getName()));
            });
            izq.add(zona, "h 212!, growx, gapbottom 16");
        }
        Bloque nota = new Bloque(new MigLayout("insets 12 14 14 14, gap 6, wrap 2", "[][grow]"), Paleta.ACERO_SUAVE, 10);
        nota.add(new JLabel(Iconos.de("alerta", 16, Paleta.AZUL_ACERO)));
        nota.add(Ui.texto("Stock bajo", Tipografia.semibold(13f), Paleta.AZUL_ACERO));
        nota.add(Ui.parrafo("Recibirás un aviso cuando queden menos de " + AlmacenDatos.STOCK_MINIMO + " unidades.", Tipografia.regular(12f), Paleta.AZUL_ACERO, 170), "span 2");
        izq.add(nota, "growx");
        cols.add(izq);

        JPanel der = Ui.transparente(new MigLayout("insets 0, gap 16 14, wrap 2, fillx", "[grow,fill][grow,fill]"));
        Boton escanear = Boton.icono("escanear", Boton.Tipo.SECUNDARIO, 44, "Escanear código");
        codigo = Campo.texto("Código de barras", e ? editar.getCodigo() : "", "Escanea o escribe el código").requerido();
        if (e) { codigo.campoTexto().setEditable(false); der.add(codigo.ayuda("El código no se cambia: ya está en las facturas."), "span 2"); }
        else { escanear.addActionListener(ev -> codigo.campoTexto().requestFocusInWindow()); der.add(codigo.conBoton(escanear), "span 2"); }
        descripcion = Campo.texto("Descripción", e ? editar.getNombre() : "", "Nombre que verá el cajero").requerido();
        der.add(descripcion, "span 2");
        precio = Campo.texto("Precio de venta", e ? Formato.monto(editar.getPrecioVenta()).replace(",", "") : "", "0.00").prefijo("RD$").requerido().enfocado();
        der.add(precio);
        stock = Campo.texto("Stock " + (e ? "actual" : "inicial"), e ? String.valueOf(editar.getStockDisponible()) : "", "0");
        der.add(stock);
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
            borrar.addActionListener(ev -> eliminar(editar));
            pieDer.add(borrar);
        }
        botonCancelar();
        botonPrincipal(e ? "Guardar cambios" : "Guardar producto", null, () -> {
            Producto p = new Producto(ModalBase.texto(codigo), ModalBase.texto(descripcion), e ? editar.getCategoria() : null, 0, 0, itbis.seleccion() == 0 ? 18 : 0, 0);
            if (ModalBase.intentar("No se pudo guardar el producto", () -> {
                    p.setPrecioVenta(ModalBase.numero(precio, "Precio de venta"));
                    p.setStockDisponible(ModalBase.entero(stock, "Stock"));
                    Service.Servicios.productos.guardar(p, !e);
                    copiarFoto(p.getCodigo());
                })) {
                Navegador.recargar();
                Navegador.aviso(e ? "Producto actualizado" : "Producto agregado", p.getNombre() + " · " + Formato.rd(p.calcularPrecioConITBIS()), Navegador.TipoAviso.EXITO);
            }
        });
    }

    
    public static void eliminar(Producto p) {
        Dialogos.confirmar("¿Eliminar " + p.getNombre() + "?", "El producto dejará de mostrarse en Ventas. Si ya tiene facturas no se puede borrar; en ese caso pon su stock en 0.", "Eliminar producto", true, () -> {
            if (ModalBase.intentar("No se pudo eliminar", () -> Service.Servicios.productos.eliminar(p))) {
                Navegador.recargar();
                Navegador.aviso("Producto eliminado", p.getNombre(), Navegador.TipoAviso.EXITO);
            }
        });
    }


    private static java.io.File elegirFoto() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Imágenes (PNG, JPG)", "png", "jpg", "jpeg"));
        if (fc.showOpenDialog(Navegador.marco()) != JFileChooser.APPROVE_OPTION) return null;
        java.io.File f = fc.getSelectedFile();
        if (f.length() > 2_000_000) { Navegador.aviso("La foto pesa más de 2 MB", "Elige una imagen más pequeña.", Navegador.TipoAviso.ERROR); return null; }
        return f;
    }

    private void copiarFoto(String cod) throws java.io.IOException {
        if (foto == null) return;
        String n = foto.getName().toLowerCase();
        String ext = n.endsWith(".png") ? ".png" : ".jpg";
        java.nio.file.Path dir = java.nio.file.Path.of("recursos", "productos");
        java.nio.file.Files.createDirectories(dir);
        for (String x : new String[]{".jpg", ".png", ".jpeg"}) java.nio.file.Files.deleteIfExists(dir.resolve(cod + x));
        java.nio.file.Files.copy(foto.toPath(), dir.resolve(cod + ext));
        Graficos.olvidarFoto(cod);
    }

    private void calcular() {
        double p;
        try { p = Double.parseDouble(precio.campoTexto().getText().replace(",", "").trim()); } catch (Exception ex) { p = 0; }
        conItbis.setText(Formato.rd(itbis.seleccion() == 0 ? p * 1.18 : p));
    }
}
