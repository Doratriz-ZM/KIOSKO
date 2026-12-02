package vista.paginas;

import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import net.miginfocom.swing.MigLayout;
import model.Cliente;
import repository.AlmacenDatos.ClienteRegistro;
import vista.componentes.*;
import vista.dialogos.FacturasClientePanel;
import vista.dialogos.NuevoClienteDialogo;
import vista.marco.Navegador;
import vista.tema.*;


public class ClientesPagina extends Pagina {

    private List<ClienteRegistro> todos = new ArrayList<>();
    private String filtro = "Todos", texto = "";
    private JPanel zonaTabla, ficha;

    public ClientesPagina() { super("[grow,fill]16[250:27%:304,fill]", "[][][grow,fill]"); }

    @Override protected String titulo() { return "Clientes"; }

    @Override protected void construir() throws SQLException {
        todos = datos.listarClientes();
        Boton nuevo = new Boton("Nuevo cliente", "mas", Boton.Tipo.PRIMARIO);
        nuevo.addActionListener(e -> new NuevoClienteDialogo(null).abrir());
        add(cabecera("Clientes", todos.size() + (todos.size() == 1 ? " cliente registrado" : " clientes registrados"), nuevo), "span 2, growx, wrap");
        JPanel filtros = Ui.transparente(new MigLayout("insets 0, gap 16", "[420!][]"));
        filtros.add(buscador("Buscar por nombre o RNC / cédula…", texto, t -> { texto = t; mostrarTabla(); }), "growx");
        JPanel chips = Ui.transparente(new MigLayout("insets 0, gap 8"));
        ButtonGroup bg = new ButtonGroup();
        for (String f : new String[]{"Todos", "Crédito fiscal (31)", "Consumo (32)"}) {
            Chip c = new Chip(f); c.setSelected(f.equals(filtro));
            c.addActionListener(e -> { filtro = f; mostrarTabla(); });
            bg.add(c); chips.add(c);
        }
        filtros.add(chips);
        add(filtros, "span 2, wrap");
        zonaTabla = Ui.transparente(new BorderLayout());
        ficha = Ui.transparente(new MigLayout("insets 0, fill"));
        add(zonaTabla, "grow");
        add(ficha, "grow");
        mostrarTabla();
    }

    private void mostrarTabla() {
        zonaTabla.removeAll(); ficha.removeAll();
        List<ClienteRegistro> lista = todos.stream().filter(r -> {
            boolean f = filtro.equals("Todos") || (filtro.startsWith("Crédito") ? "31".equals(r.tipoEcf()) : "32".equals(r.tipoEcf()));
            String rnc = r.cliente().getRncCedula() == null ? "" : r.cliente().getRncCedula();
            return f && (texto.isEmpty() || r.cliente().getNombre().toLowerCase().contains(texto) || rnc.contains(texto.replace("-", "")));
        }).collect(Collectors.toList());

        if (lista.isEmpty()) {
            zonaTabla.add(vacio("usuarios", todos.isEmpty() ? "Aún no hay clientes" : "Sin resultados",
                todos.isEmpty() ? "Registra tu primer cliente con «Nuevo cliente»." : "Prueba con otro nombre o RNC."));
            ficha.add(vacio("usuario", "Selecciona un cliente", null), "growx, aligny top");
        } else {
            List<Tabla.Columna<ClienteRegistro>> cols = List.of(
                Tabla.<ClienteRegistro>col("Nombre / Razón social", 214, r -> r.cliente().getNombre()).fuerte(),
                Tabla.<ClienteRegistro>col("RNC / Cédula", 130, r -> Formato.rnc(r.cliente().getRncCedula())).orden(r -> nvl(r.cliente().getRncCedula())),
                Tabla.<ClienteRegistro>col("e-CF", 144, r -> Insignia.tipoEcf(r.tipoEcf())).orden(r -> nvl(r.tipoEcf())),
                Tabla.<ClienteRegistro>col("Teléfono", 138, r -> nvl(r.cliente().getTelefono())),
                Tabla.<ClienteRegistro>colDer("Facturado (mes)", 140, r -> Formato.rd(r.facturadoMes())).orden(ClienteRegistro::facturadoMes));
            Tabla<ClienteRegistro> t = new Tabla<>(cols, lista);
            t.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting() && t.filaSeleccionada() != null) mostrar(t.filaSeleccionada()); });
            zonaTabla.add(t.enTarjeta());
            t.setRowSelectionInterval(0, 0);
        }
        zonaTabla.revalidate(); zonaTabla.repaint(); ficha.revalidate(); ficha.repaint();
    }

    private static String nvl(String s) { return s == null || s.isBlank() ? "—" : s; }

    private void mostrar(ClienteRegistro r) {
        Cliente c = r.cliente();
        ficha.removeAll();
        Tarjeta t = new Tarjeta(new MigLayout()).relleno(18, 20, 18, 20);
        t.setLayout(new MigLayout("insets 0, gap 0, wrap 1, fillx", "[grow,fill]"));
        JPanel cab = Ui.transparente(new MigLayout("insets 0, gap 0", "[]12[grow]", "[][]"));
        cab.add(Graficos.avatar(r.iniciales(), 48, "31".equals(r.tipoEcf()) ? Paleta.AZUL_ACERO : Paleta.AZUL_PETROLEO), "spany 2");
        cab.add(Ui.parrafo(c.getNombre(), Tipografia.semibold(16f), Paleta.CARBON, 190), "wrap");
        cab.add(Ui.ayuda("Código " + r.id()));
        t.add(cab, "gapbottom 12");
        if (r.tieneRnc()) t.add(new Insignia(c.getRncCedula().length() == 11 ? "Cédula registrada" : "RNC registrado", "ok", Paleta.OK_FONDO, Paleta.OK_BORDE, Paleta.OK_TEXTO, Tipografia.semibold(11f), 8, 3, 6), "growx 0, gapbottom 14");
        t.add(Campo.texto("RNC / Cédula", r.tieneRnc() ? Formato.rnc(c.getRncCedula()) : "", "Sin RNC"), "gapbottom 10");
        t.add(Campo.lista("Tipo de comprobante", "31".equals(r.tipoEcf()) ? "31 · Crédito fiscal" : "32 · Consumo", "31 · Crédito fiscal", "32 · Consumo"), "gapbottom 10");
        t.add(Campo.texto("Dirección", c.getDireccion() == null ? "" : c.getDireccion(), "Sin dirección"), "gapbottom 10");
        t.add(Campo.texto("Teléfono", c.getTelefono() == null ? "" : c.getTelefono(), "Sin teléfono"), "gapbottom 14");
        Bloque res = new Bloque(new MigLayout("insets 10 12 10 12, gap 0, wrap 1"), Paleta.GRIS_CLARO, 8);
        res.add(Ui.ayuda("Facturas este mes"));
        res.add(Ui.texto(r.facturasMes() + " · " + Formato.rd(r.facturadoMes()), Tipografia.semibold(14f), Paleta.CARBON), "gaptop 2");
        t.add(res, "gapbottom 14");
        JPanel b = Ui.transparente(new MigLayout("insets 0, gap 12, fillx", "[grow,fill][grow,fill]"));
        Boton ver = new Boton("Ver facturas", null, Boton.Tipo.CONTORNO_ACERO, 44);
        ver.addActionListener(e -> {
            try { Navegador.lateral(new FacturasClientePanel(r, datos.comprobantesDeCliente(r.id()))); }
            catch (SQLException ex) { Navegador.aviso("No se pudieron cargar las facturas", ex.getMessage(), Navegador.TipoAviso.ERROR); }
        });
        Boton editar = new Boton("Editar", Boton.Tipo.PRIMARIO);
        editar.addActionListener(e -> new NuevoClienteDialogo(r).abrir());
        b.add(ver); b.add(editar);
        t.add(b);
        ficha.add(desplazable(t), "grow");
        ficha.revalidate(); ficha.repaint();
    }
}
