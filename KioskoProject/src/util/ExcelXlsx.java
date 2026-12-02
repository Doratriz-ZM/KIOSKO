package util;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;


public final class ExcelXlsx {

    public static final class Hoja {
        final String nombre;
        final List<String> encabezados;
        final List<Object[]> filas = new ArrayList<>();
        final int[] anchos;
        public Hoja(String nombre, List<String> encabezados, int... anchos) {
            this.nombre = nombre.length() > 31 ? nombre.substring(0, 31) : nombre;
            this.encabezados = encabezados;
            this.anchos = anchos;
        }
        public Hoja fila(Object... valores) { filas.add(valores); return this; }
    }

    private final List<Hoja> hojas = new ArrayList<>();

    public Hoja hoja(String nombre, List<String> encabezados, int... anchos) {
        Hoja h = new Hoja(nombre, encabezados, anchos);
        hojas.add(h);
        return h;
    }

    public void guardar(Path destino) throws IOException {
        try (OutputStream os = Files.newOutputStream(destino); ZipOutputStream z = new ZipOutputStream(os)) {
            poner(z, "[Content_Types].xml", tiposContenido());
            poner(z, "_rels/.rels", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                + "</Relationships>");
            poner(z, "xl/workbook.xml", libro());
            poner(z, "xl/_rels/workbook.xml.rels", relacionesLibro());
            poner(z, "xl/styles.xml", estilos());
            for (int i = 0; i < hojas.size(); i++) poner(z, "xl/worksheets/sheet" + (i + 1) + ".xml", hoja(hojas.get(i)));
        }
    }

    private String tiposContenido() {
        StringBuilder s = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
            + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
            + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
            + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
            + "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>");
        for (int i = 0; i < hojas.size(); i++)
            s.append("<Override PartName=\"/xl/worksheets/sheet").append(i + 1)
             .append(".xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>");
        return s.append("</Types>").toString();
    }

    private String libro() {
        StringBuilder s = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" "
            + "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\"><sheets>");
        for (int i = 0; i < hojas.size(); i++)
            s.append("<sheet name=\"").append(esc(hojas.get(i).nombre)).append("\" sheetId=\"").append(i + 1).append("\" r:id=\"rId").append(i + 1).append("\"/>");
        return s.append("</sheets></workbook>").toString();
    }

    private String relacionesLibro() {
        StringBuilder s = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">");
        for (int i = 0; i < hojas.size(); i++)
            s.append("<Relationship Id=\"rId").append(i + 1).append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet")
             .append(i + 1).append(".xml\"/>");
        s.append("<Relationship Id=\"rId").append(hojas.size() + 1).append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>");
        return s.append("</Relationships>").toString();
    }


    private static String estilos() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
            + "<numFmts count=\"1\"><numFmt numFmtId=\"164\" formatCode=\"dd/mm/yyyy\"/></numFmts>"
            + "<fonts count=\"2\"><font><sz val=\"11\"/><name val=\"Calibri\"/></font>"
            + "<font><b/><sz val=\"11\"/><color rgb=\"FFFFFFFF\"/><name val=\"Calibri\"/></font></fonts>"
            + "<fills count=\"3\"><fill><patternFill patternType=\"none\"/></fill><fill><patternFill patternType=\"gray125\"/></fill>"
            + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF0F1D2B\"/><bgColor indexed=\"64\"/></patternFill></fill></fills>"
            + "<borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders>"
            + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
            + "<cellXfs count=\"5\">"
            + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
            + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"2\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\"/>"
            + "<xf numFmtId=\"4\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyNumberFormat=\"1\"/>"
            + "<xf numFmtId=\"164\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyNumberFormat=\"1\"/>"
            + "<xf numFmtId=\"1\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyNumberFormat=\"1\"/>"
            + "</cellXfs><cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles></styleSheet>";
    }

    private static String hoja(Hoja h) {
        StringBuilder s = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
            + "<sheetViews><sheetView workbookViewId=\"0\"><pane ySplit=\"1\" topLeftCell=\"A2\" activePane=\"bottomLeft\" state=\"frozen\"/></sheetView></sheetViews>");
        if (h.anchos.length > 0) {
            s.append("<cols>");
            for (int i = 0; i < h.anchos.length; i++)
                s.append("<col min=\"").append(i + 1).append("\" max=\"").append(i + 1).append("\" width=\"").append(h.anchos[i]).append("\" customWidth=\"1\"/>");
            s.append("</cols>");
        }
        s.append("<sheetData>");
        s.append("<row r=\"1\">");
        for (int c = 0; c < h.encabezados.size(); c++) celda(s, c, 1, h.encabezados.get(c), 1);
        s.append("</row>");
        int r = 2;
        for (Object[] f : h.filas) {
            s.append("<row r=\"").append(r).append("\">");
            for (int c = 0; c < f.length; c++) celda(s, c, r, f[c], -1);
            s.append("</row>");
            r++;
        }
        s.append("</sheetData>");
        if (!h.filas.isEmpty())
            s.append("<autoFilter ref=\"A1:").append(columna(h.encabezados.size() - 1)).append(r - 1).append("\"/>");
        return s.append("</worksheet>").toString();
    }

    private static void celda(StringBuilder s, int c, int r, Object v, int estilo) {
        if (v == null) return;
        String ref = columna(c) + r;
        if (v instanceof LocalDate d) {
            long serial = d.toEpochDay() + 25569;   // dias desde 1899-12-30
            s.append("<c r=\"").append(ref).append("\" s=\"3\"><v>").append(serial).append("</v></c>");
        } else if (v instanceof Integer || v instanceof Long) {
            s.append("<c r=\"").append(ref).append("\" s=\"4\"><v>").append(v).append("</v></c>");
        } else if (v instanceof Number n) {
            s.append("<c r=\"").append(ref).append("\" s=\"").append(estilo < 0 ? 2 : estilo).append("\"><v>")
             .append(String.format(Locale.US, "%.2f", n.doubleValue())).append("</v></c>");
        } else {
            s.append("<c r=\"").append(ref).append("\" t=\"inlineStr\"").append(estilo > 0 ? " s=\"" + estilo + "\"" : "")
             .append("><is><t xml:space=\"preserve\">").append(esc(v.toString())).append("</t></is></c>");
        }
    }

    private static String columna(int c) {
        StringBuilder s = new StringBuilder();
        for (c++; c > 0; c = (c - 1) / 26) s.insert(0, (char) ('A' + (c - 1) % 26));
        return s.toString();
    }

    private static String esc(String s) {
        StringBuilder b = new StringBuilder();
        for (char ch : s.toCharArray()) {
            switch (ch) {
                case '&' -> b.append("&amp;");
                case '<' -> b.append("&lt;");
                case '>' -> b.append("&gt;");
                case '"' -> b.append("&quot;");
                default -> { if (ch >= 0x20 || ch == '\t' || ch == '\n') b.append(ch); }
            }
        }
        return b.toString();
    }

    private static void poner(ZipOutputStream z, String nombre, String contenido) throws IOException {
        z.putNextEntry(new ZipEntry(nombre));
        z.write(contenido.getBytes(StandardCharsets.UTF_8));
        z.closeEntry();
    }
}
