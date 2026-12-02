package Service;

import java.io.IOException;
import java.io.OutputStream;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import model.DetalleVenta;
import repository.AlmacenDatos.ComprobanteRegistro;
import util.ExcelXlsx;
import util.PdfImagenes;


public class ExportacionService {

    private static final List<String> COLUMNAS = List.of("Número", "Tipo", "Fecha", "Cliente", "RNC / Cédula", "Subtotal", "ITBIS", "Total", "Estado DGII");

    public void excel(List<ComprobanteRegistro> lista, boolean detalle, Path destino) throws IOException {
        ExcelXlsx libro = new ExcelXlsx();
        ExcelXlsx.Hoja h = libro.hoja("Comprobantes", COLUMNAS, 17, 22, 12, 32, 15, 14, 12, 14, 14);
        for (ComprobanteRegistro c : lista)
            h.fila(c.numero(), c.tipoTexto(), c.fecha(), c.esCierre() ? "" : c.clienteNombre(), c.clienteRnc(),
                   signo(c, c.subtotal()), signo(c, c.itbis()), c.totalConSigno(), c.estado().name());
        if (detalle) {
            ExcelXlsx.Hoja d = libro.hoja("Detalle", List.of("Número", "Fecha", "Producto", "Código", "Cantidad", "Precio", "ITBIS %", "Importe"), 17, 12, 32, 15, 10, 12, 9, 14);
            for (ComprobanteRegistro c : lista)
                for (DetalleVenta l : c.detalles())
                    d.fila(c.numero(), c.fecha(), l.getProducto().getNombre(), l.getProducto().getCodigo(), l.getCantidad(),
                           l.getProducto().getPrecioVenta(), (int) Math.round(l.getProducto().getItbis()), l.getSubtotal());
        }
        ExcelXlsx.Hoja r = libro.hoja("Resumen", List.of("Tipo", "Cantidad", "Subtotal", "ITBIS", "Total"), 28, 11, 15, 13, 15);
        for (String t : new String[]{"31", "32", "34", "CIE"}) {
            List<ComprobanteRegistro> g = lista.stream().filter(c -> t.equals("CIE") ? c.esCierre() : t.equals("34") ? c.esNotaCredito() : !c.esCierre() && !c.esNotaCredito() && t.equals(c.tipoEcf())).toList();
            if (g.isEmpty()) continue;
            r.fila(g.get(0).tipoTexto(), g.size(), g.stream().mapToDouble(c -> signo(c, c.subtotal())).sum(),
                   g.stream().mapToDouble(c -> signo(c, c.itbis())).sum(), g.stream().mapToDouble(ComprobanteRegistro::totalConSigno).sum());
        }
        libro.guardar(destino);
    }

    public void csv(List<ComprobanteRegistro> lista, boolean detalle, Path destino) throws IOException {
        try (Writer w = Files.newBufferedWriter(destino, StandardCharsets.UTF_8)) {
            w.write('﻿');  
            String cab = String.join(",", COLUMNAS.stream().map(ExportacionService::csv).toList());
            if (detalle) cab += ",Producto,Código,Cantidad,Precio,ITBIS %,Importe";
            w.write(cab + "\r\n");
            for (ComprobanteRegistro c : lista) {
                String base = String.join(",", csv(c.numero()), csv(c.tipoTexto()), csv(c.fecha().toString()), csv(c.esCierre() ? "" : c.clienteNombre()),
                        csv(c.clienteRnc()), m(signo(c, c.subtotal())), m(signo(c, c.itbis())), m(c.totalConSigno()), csv(c.estado().name()));
                if (!detalle || c.detalles().isEmpty()) { w.write(base + (detalle ? ",,,,,," : "") + "\r\n"); continue; }
                for (DetalleVenta l : c.detalles())
                    w.write(base + "," + String.join(",", csv(l.getProducto().getNombre()), csv(l.getProducto().getCodigo()), String.valueOf(l.getCantidad()),
                            m(l.getProducto().getPrecioVenta()), String.valueOf(Math.round(l.getProducto().getItbis())), m(l.getSubtotal())) + "\r\n");
            }
        }
    }


    public void xmlZip(List<ComprobanteRegistro> lista, Path destino) throws IOException {
        try (OutputStream os = Files.newOutputStream(destino); ZipOutputStream z = new ZipOutputStream(os)) {
            for (ComprobanteRegistro c : lista) {
                if (c.esCierre() || c.encf() == null) continue;
                z.putNextEntry(new ZipEntry(c.encf() + ".xml"));
                z.write(XmlECF.generar(c).getBytes(StandardCharsets.UTF_8));
                z.closeEntry();
            }
        }
    }

    public void xml(ComprobanteRegistro c, Path destino) throws IOException {
        Files.writeString(destino, XmlECF.generar(c), StandardCharsets.UTF_8);
    }

  
    public void pdf(List<PdfImagenes.Pagina> paginas, Path destino) throws IOException {
        PdfImagenes.escribir(paginas, destino);
    }

    private static double signo(ComprobanteRegistro c, double v) { return c.esNotaCredito() ? -v : v; }
    private static String m(double v) { return String.format(Locale.US, "%.2f", v); }
    private static String csv(String s) {
        if (s == null) return "";
        return s.contains(",") || s.contains("\"") || s.contains("\n") ? "\"" + s.replace("\"", "\"\"") + "\"" : s;
    }
}
