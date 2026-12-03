package vista.paginas;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import model.Producto;
import repository.AlmacenDatos;
import vista.componentes.*;
import vista.dialogos.Dialogos;
import vista.dialogos.NuevoProductoDialogo;
import vista.dialogos.ModalBase;
import vista.marco.Navegador;
import vista.tema.*;


public class ProductosPagina extends Pagina {

    private List<Producto> todos = new ArrayList<>();
    private String filtro = "Todos", texto = "";
    private JPanel zonaTabla, panel;

    public ProductosPagina() { super("[grow,fill]16[240:26%:288,fill]", "[][][grow,fill]"); }

    @Override protected String titulo() { return "Productos e inventario"; }

    @Override protected void construir() throws SQLException {
        todos = datos.listarProductos();
        long bajos = todos.stream().filter(AlmacenDatos::stockBajo).count();
        Boton nuevo = new Boton("Nuevo producto", "mas", Boton.Tipo.PRIMARIO);
        nuevo.addActionListener(e -> new NuevoProductoDialogo(null).abrir());
        add(cabecera("Productos e inventario", todos.size() + " productos · " + bajos + " con stock bajo", nuevo), "span 2, growx, wrap");

        JPanel filtros = Ui.transparente(new MigLayout("insets 0, gap 16", "[360!][]"));
        filtros.add(buscador("Buscar por código o descripción…", texto, t -> { texto = t; mostrarTabla(); }), "growx");
        JPanel chips = Ui.transparente(new MigLayout("insets 0, gap 8"));
        ButtonGroup bg = new ButtonGroup();
        for (String f : new String[]{"Todos", "Stock bajo", "Gravados", "Exentos de ITBIS"}) {
            Chip c = new Chip(f); c.setSelected(f.equals(filtro));
            c.addActionListener(e -> { filtro = f; mostrarTabla(); });
            bg.add(c); chips.add(c);
        }
        filtros.add(chips);
        add(filtros, "span 2, wrap");

        zonaTabla = Ui.transparente(new BorderLayout());
        panel = Ui.transparente(new MigLayout("insets 0, fill"));
        add(zonaTabla, "grow");
        add(panel, "grow");
        mostrarTabla();
    }

    private void mostrarTabla() {
        zonaTabla.removeAll(); panel.removeAll();
        List<Producto> lista = todos.stream().filter(p -> {
            boolean f;
            switch (filtro) {
                case "Stock bajo": f = AlmacenDatos.stockBajo(p); break;
                case "Gravados": f = p.getItbis() > 0; break;
                case "Exentos de ITBIS": f = p.getItbis() == 0; break;
                default: f = true;
            }
            return f && (texto.isEmpty() || p.getNombre().toLowerCase().contains(texto) || p.getCodigo().toLowerCase().contains(texto));
        }).collect(Collectors.toList());

        if (lista.isEmpty()) {
            zonaTabla.add(vacio("paquete", todos.isEmpty() ? "Aún no hay productos" : "Sin resultados",
                todos.isEmpty() ? "Agrega tu primer producto con el botón «Nuevo producto»." : "Prueba con otro texto o filtro."));
            panel.add(vacio("editar", "Selecciona un producto", null), "growx, aligny top");
        } else {
            List<Tabla.Columna<Producto>> cols = List.of(
                Tabla.<Producto>col("", 64, p -> Graficos.fotoProducto(p, 36, 36, 6)),
                Tabla.<Producto>col("Código", 110, Producto::getCodigo),
                Tabla.<Producto>col("Descripción", 220, Producto::getNombre).fuerte(),
                Tabla.<Producto>colDer("Precio", 120, p -> Formato.rd(p.getPrecioVenta())).orden(Producto::getPrecioVenta),
                Tabla.<Producto>col("ITBIS", 90, p -> p.getItbis() == 0 ? Insignia.suave("Exento", Paleta.GRIS_CLARO, Paleta.TEXTO_SUAVE) : Insignia.suave(Formato.entero(Math.round(p.getItbis())) + "%", Paleta.ACERO_SUAVE, Paleta.AZUL_ACERO)).orden(Producto::getItbis),
                Tabla.<Producto>colDer("Stock", 100, ProductosPagina::stock).orden(Producto::getStockDisponible),
                Tabla.<Producto>col("", 84, p -> acciones()));
            Tabla<Producto> t = new Tabla<>(cols, lista);
            t.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting() && t.filaSeleccionada() != null) editar(t.filaSeleccionada()); });
            t.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    int c = t.columnAtPoint(e.getPoint()), r = t.rowAtPoint(e.getPoint());
                    if (r < 0 || c != cols.size() - 1) return;
                    Producto p = t.fila(r);
                    int x = e.getX() - t.getCellRect(r, c, false).x;
                    if (x < 44) new NuevoProductoDialogo(p).abrir();
                    else NuevoProductoDialogo.eliminar(p);
                }
            });
            zonaTabla.add(t.enTarjeta());
            int sel = 0;
            for (int i = 0; i < lista.size(); i++) if (AlmacenDatos.stockBajo(lista.get(i))) { sel = i; break; }
            t.setRowSelectionInterval(sel, sel);
        }
        zonaTabla.revalidate(); zonaTabla.repaint(); panel.revalidate(); panel.repaint();
    }

    private static JComponent stock(Producto p) {
        JPanel s = Ui.transparente(new MigLayout("insets 0, gap 6"));
        boolean bajo = AlmacenDatos.stockBajo(p);
        if (bajo) s.add(new JLabel(Iconos.de("alerta", 16, new Color(0xB07A00))));
        s.add(Ui.texto(Formato.entero(p.getStockDisponible()), Tipografia.semibold(14f), bajo ? Paleta.COND_TEXTO : Paleta.CARBON));
        return s;
    }

    private static JComponent acciones() {
        JPanel a = Ui.transparente(new MigLayout("insets 0, gap 12"));
        a.add(new JLabel(Iconos.de("editar", 18, Paleta.AZUL_ACERO)));
        a.add(new JLabel(Iconos.de("papelera", 18, Paleta.TEXTO_SUAVE)));
        return a;
    }


    private void editar(Producto p) {
        panel.removeAll();
        Tarjeta t = new Tarjeta(new MigLayout()).relleno(18, 20, 18, 20);
        t.setLayout(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[grow,fill]"));
        JPanel cab = Ui.transparente(new MigLayout("insets 0, gap 0, fillx", "[grow][]"));
        cab.add(Ui.tituloTarjeta("Editar producto"));
        Boton ajustar = Boton.icono("ajustes", Boton.Tipo.SUAVE, 32, "Ajustar stock");
        ajustar.addActionListener(e -> Dialogos.ajustarStock(p));
        cab.add(ajustar);
        t.add(cab, "gapbottom 14");
        JComponent foto = Graficos.fotoProducto(p, 248, 96, 8);
        foto.setCursor(Ui.mano());
        foto.setToolTipText("Cambiar foto o editar todos los datos");
        Ui.alClic(foto, () -> new NuevoProductoDialogo(p).abrir());
        t.add(foto, "h 96!, wmin 0, gapbottom 14");
        Campo cod = Campo.texto("Código", p.getCodigo(), null);
        cod.campoTexto().setEditable(false);
        t.add(cod, "gapbottom 10");
        Campo desc = Campo.texto("Descripción", p.getNombre(), null);
        t.add(desc, "gapbottom 10");
        JPanel dos = Ui.transparente(new MigLayout("insets 0, gap 12, fillx", "[grow,fill][grow,fill]"));
        Campo precio = Campo.texto("Precio", Formato.monto(p.getPrecioVenta()).replace(",", ""), null);
        Campo stock = Campo.texto("Stock", String.valueOf(p.getStockDisponible()), null);
        dos.add(precio);
        dos.add(stock);
        t.add(dos, "gapbottom 10");
        Campo itbis = Campo.lista("ITBIS", "18% · Tasa general", "Exento");
        ((JComboBox<?>) itbis.control()).setSelectedIndex(p.getItbis() == 0 ? 1 : 0);
        t.add(itbis, "gapbottom 18");
        if (AlmacenDatos.stockBajo(p)) {
            Bloque av = new Bloque(new MigLayout("insets 10 12 10 12, gap 8", "[][grow]"), Paleta.COND_FONDO, 8).borde(Paleta.COND_BORDE);
            av.add(new JLabel(Iconos.de("alerta", 16, Paleta.COND_TEXTO)));
            JLabel l = Ui.texto(p.getStockDisponible() <= 0 ? "Agotado · Reponer" : "Stock bajo · Reponer", Tipografia.semibold(12f), Paleta.COND_TEXTO);
            Ui.alClic(l, () -> Dialogos.ajustarStock(p));
            av.add(l);
            t.add(av, "gapbottom 14");
        }
        JPanel b = Ui.transparente(new MigLayout("insets 0, gap 12, fillx", "[grow,fill][grow,fill]"));
        Boton cancelar = new Boton("Cancelar", Boton.Tipo.CONTORNO);
        cancelar.addActionListener(e -> editar(p));
        Boton guardar = new Boton("Guardar", Boton.Tipo.PRIMARIO);
        guardar.addActionListener(e -> {
            Producto n = new Producto(p.getCodigo(), ModalBase.texto(desc), p.getCategoria(), p.getPrecioCompra(), 0, ModalBase.indice(itbis) == 0 ? 18 : 0, 0);
            if (ModalBase.intentar("No se pudo guardar", () -> {
                    n.setPrecioVenta(ModalBase.numero(precio, "Precio"));
                    n.setStockDisponible(ModalBase.entero(stock, "Stock"));
                    Service.Servicios.productos.guardar(n, false);
                })) {
                Navegador.recargar();
                Navegador.aviso("Producto actualizado", n.getNombre(), Navegador.TipoAviso.EXITO);
            }
        });
        b.add(cancelar); b.add(guardar);
        t.add(b);
        panel.add(desplazable(t), "grow");
        panel.revalidate(); panel.repaint();
    }
}
