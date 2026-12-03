package vista.componentes;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;


public final class Formato {
    private Formato() {}

    public static final Locale ES = Locale.forLanguageTag("es-DO");
    private static final DecimalFormat DINERO = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));
    private static final DecimalFormat ENTERO = new DecimalFormat("#,##0", DecimalFormatSymbols.getInstance(Locale.US));
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");


    public static String rd(double v) { if (Math.abs(v) < 0.005) v = 0; return v < 0 ? "− RD$ " + DINERO.format(-v) : "RD$ " + DINERO.format(v); }


    public static String monto(double v) { return DINERO.format(v); }

    public static String entero(long v) { return ENTERO.format(v); }


    public static String miles(double v) { return v >= 1000 ? String.format(Locale.US, "%.1fk", v / 1000) : String.valueOf(Math.round(v)); }

    public static String fecha(LocalDate d) { return d == null ? "—" : d.format(FECHA); }


    public static String fechaLarga(LocalDate d) {
        String dia = d.getDayOfWeek().getDisplayName(TextStyle.FULL, ES);
        return Character.toUpperCase(dia.charAt(0)) + dia.substring(1) + " " + d.getDayOfMonth() + " de " + d.getMonth().getDisplayName(TextStyle.FULL, ES);
    }


    public static String diaCorto(LocalDate d) {
        String s = d.getDayOfWeek().getDisplayName(TextStyle.SHORT, ES).replace(".", "");
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }


    public static String diaMes(LocalDate d) { return d.getDayOfMonth() + " " + d.getMonth().getDisplayName(TextStyle.SHORT, ES).replace(".", ""); }


    public static String variacion(double actual, double anterior) {
        if (anterior <= 0) return actual > 0 ? "Sin ventas antes" : "—";
        double p = (actual - anterior) / anterior * 100;
        return (p >= 0 ? "+" : "−") + String.format(Locale.US, "%.1f%%", Math.abs(p));
    }


    public static String saludo() {
        int h = java.time.LocalTime.now().getHour();
        return h < 12 ? "Buenos días" : h < 19 ? "Buenas tardes" : "Buenas noches";
    }


    public static String rnc(String r) {
        if (r == null || r.isBlank()) return "—";
        if (r.length() == 9) return r.substring(0, 3) + "-" + r.substring(3, 8) + "-" + r.substring(8);
        if (r.length() == 11) return r.substring(0, 3) + "-" + r.substring(3, 10) + "-" + r.substring(10);
        return r;
    }
}
