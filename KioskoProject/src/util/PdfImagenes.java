package util;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.MemoryCacheImageOutputStream;



public final class PdfImagenes {

    private PdfImagenes() {}

    public record Pagina(BufferedImage imagen, double anchoPt, double altoPt) {}

    public static void escribir(List<Pagina> paginas, Path destino) throws IOException {
        if (paginas.isEmpty()) throw new IOException("No hay páginas para el PDF.");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        escribirTexto(out, "%PDF-1.4\n%âãÏÓ\n");
        int n = paginas.size();


        offsets.add(out.size());
        escribirTexto(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");
        offsets.add(out.size());
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < n; i++) kids.append(3 + i * 3).append(" 0 R ");
        escribirTexto(out, "2 0 obj\n<< /Type /Pages /Kids [" + kids + "] /Count " + n + " >>\nendobj\n");
        for (int i = 0; i < n; i++) {
            Pagina p = paginas.get(i);
            int pag = 3 + i * 3, cont = pag + 1, img = pag + 2;
            String w = num(p.anchoPt()), h = num(p.altoPt());
            offsets.add(out.size());
            escribirTexto(out, pag + " 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + w + " " + h + "] "
                    + "/Resources << /XObject << /Im" + i + " " + img + " 0 R >> >> /Contents " + cont + " 0 R >>\nendobj\n");
            byte[] contenido = ("q " + w + " 0 0 " + h + " 0 0 cm /Im" + i + " Do Q\n").getBytes(StandardCharsets.US_ASCII);
            offsets.add(out.size());
            escribirTexto(out, cont + " 0 obj\n<< /Length " + contenido.length + " >>\nstream\n");
            out.write(contenido);
            escribirTexto(out, "endstream\nendobj\n");
            BufferedImage rgb = aRgb(p.imagen());
            byte[] jpg = jpeg(rgb, 0.92f);
            offsets.add(out.size());
            escribirTexto(out, img + " 0 obj\n<< /Type /XObject /Subtype /Image /Width " + rgb.getWidth() + " /Height " + rgb.getHeight()
                    + " /ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /DCTDecode /Length " + jpg.length + " >>\nstream\n");
            out.write(jpg);
            escribirTexto(out, "\nendstream\nendobj\n");
        }
        int xref = out.size();
        StringBuilder x = new StringBuilder("xref\n0 " + (offsets.size() + 1) + "\n0000000000 65535 f \n");
        for (int o : offsets) x.append(String.format("%010d 00000 n \n", o));
        x.append("trailer\n<< /Size ").append(offsets.size() + 1).append(" /Root 1 0 R >>\nstartxref\n").append(xref).append("\n%%EOF\n");
        escribirTexto(out, x.toString());
        Files.write(destino, out.toByteArray());
    }

    private static String num(double v) { return String.format(Locale.US, "%.2f", v); }

    private static void escribirTexto(OutputStream out, String s) throws IOException {
        out.write(s.getBytes(StandardCharsets.ISO_8859_1));
    }

    private static BufferedImage aRgb(BufferedImage src) {
        if (src.getType() == BufferedImage.TYPE_INT_RGB) return src;
        BufferedImage b = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = b.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, b.getWidth(), b.getHeight());
        g.drawImage(src, 0, 0, null);
        g.dispose();
        return b;
    }

    private static byte[] jpeg(BufferedImage img, float calidad) throws IOException {
        Iterator<ImageWriter> it = ImageIO.getImageWritersByFormatName("jpeg");
        ImageWriter w = it.next();
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        try (MemoryCacheImageOutputStream ios = new MemoryCacheImageOutputStream(b)) {
            w.setOutput(ios);
            ImageWriteParam p = w.getDefaultWriteParam();
            p.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            p.setCompressionQuality(calidad);
            w.write(null, new IIOImage(img, null, null), p);
        } finally {
            w.dispose();
        }
        return b.toByteArray();
    }
}
