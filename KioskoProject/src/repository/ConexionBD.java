package repository;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;


public final class ConexionBD {

    private static Properties config;

    private ConexionBD() {}

    public static synchronized Properties config() {
        if (config != null) return config;
        Properties p = new Properties();
        p.setProperty("servidor", "Doratriz\\SQLEXPRESS");
        p.setProperty("base", "Kiosko");
        p.setProperty("seguridadIntegrada", "false");
        p.setProperty("usuario", "kiosko_app");
        p.setProperty("clave", "casita23!");
        try {
            Path archivo = Path.of("kiosko.properties");
            if (Files.exists(archivo)) {
                try (InputStream in = Files.newInputStream(archivo)) { p.load(in); }
            } else {
                try (InputStream in = ConexionBD.class.getResourceAsStream("/kiosko.properties")) { if (in != null) p.load(in); }
            }
        } catch (Exception e) {
            System.err.println("No se pudo leer kiosko.properties: " + e.getMessage());
        }
        config = p;
        return p;
    }

    public static String url() {
        String prueba = System.getProperty("kiosko.url"); //pruebaaaaaas 
        if (prueba != null) return prueba;
        Properties p = config();
        StringBuilder u = new StringBuilder("jdbc:sqlserver://").append(p.getProperty("servidor").trim());
        String puerto = p.getProperty("puerto", "").trim();
        if (!puerto.isEmpty()) u.append(':').append(puerto);
        u.append(";databaseName=").append(p.getProperty("base").trim())
         .append(";encrypt=true;trustServerCertificate=true;loginTimeout=5;applicationName=Kiosko");
        if (Boolean.parseBoolean(p.getProperty("seguridadIntegrada", "false").trim())) {
            u.append(";integratedSecurity=true");
        }
        return u.toString();
    }


    public static Connection abrir() throws SQLException {
        if (System.getProperty("kiosko.url") != null) return DriverManager.getConnection(url());
        Properties p = config();
        if (Boolean.parseBoolean(p.getProperty("seguridadIntegrada", "false").trim())) {
            return DriverManager.getConnection(url());
        }
        return DriverManager.getConnection(
                url(),
                p.getProperty("usuario", "kiosko_app").trim(),
                p.getProperty("clave", "casita23!").trim()
        );
    }


    public static String descripcion() {
        return config().getProperty("servidor") + " · " + config().getProperty("base");
    }
}