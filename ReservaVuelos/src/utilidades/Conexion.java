package utilidades;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Conexion {

    private static final String RUTA_CONFIG = "db.properties";
    private static final Properties PROPIEDADES = new Properties();

    static {
        try (InputStream entrada = new FileInputStream(RUTA_CONFIG)) {
            PROPIEDADES.load(entrada);
        } catch (IOException e) {
            throw new ExceptionInInitializerError(
                    "No se pudo cargar '" + RUTA_CONFIG + "'. Copia 'db.properties.example' a 'db.properties' y configura tus credenciales: " + e.getMessage()
            );
        }
    }

    private Conexion() {
    }

    public static Connection getConexion() throws SQLException {
        String url = PROPIEDADES.getProperty("db.url");
        String usuario = PROPIEDADES.getProperty("db.usuario");
        String password = PROPIEDADES.getProperty("db.password");

        if (url == null || usuario == null || password == null) {
            throw new SQLException("Faltan propiedades obligatorias (db.url, db.usuario, db.password) en " + RUTA_CONFIG);
        }

        return DriverManager.getConnection(url.trim(), usuario.trim(), password.trim());
    }
}
