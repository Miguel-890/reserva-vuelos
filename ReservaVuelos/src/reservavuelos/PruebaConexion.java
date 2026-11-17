package reservavuelos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import utilidades.Conexion;

public class PruebaConexion {

    public static void main(String[] args) {
        String sql = "SELECT 1";

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next() && rs.getInt(1) == 1) {
                System.out.println("Conexión exitosa a MySQL.");
                System.out.println("Base de datos: " + con.getCatalog());
                System.out.println("Motor: " + con.getMetaData().getDatabaseProductName()
                        + " " + con.getMetaData().getDatabaseProductVersion());
            }

        } catch (SQLException e) {
            System.err.println("Error al conectar con MySQL (SQLState: " + e.getSQLState() + "): " + e.getMessage());
        }
    }
}