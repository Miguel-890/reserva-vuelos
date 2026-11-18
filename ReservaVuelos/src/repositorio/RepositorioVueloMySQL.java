package repositorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import modelo.TamanoAvion;
import modelo.Vuelo;
import utilidades.Conexion;
import utilidades.Validador;

public class RepositorioVueloMySQL implements Repositorio<Vuelo> {

    private final ArrayList<Vuelo> vuelos = new ArrayList<>();

    public RepositorioVueloMySQL() {
        cargarDesdeBD();
    }

    private void cargarDesdeBD() {
        vuelos.clear();
        String sql = "SELECT codigo_vuelo, origen, destino, fecha_hora_salida, tamano_avion, precio_base "
                + "FROM vuelo ORDER BY codigo_vuelo ASC";

        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                vuelos.add(reconstruirVuelo(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al cargar vuelos desde MySQL: " + e.getMessage(), e);
        }
    }

    private Vuelo reconstruirVuelo(ResultSet rs) throws SQLException {
        String codigoVuelo = rs.getString("codigo_vuelo");
        String origen = rs.getString("origen");
        String destino = rs.getString("destino");
        Timestamp fechaSql = rs.getTimestamp("fecha_hora_salida");
        LocalDateTime fechaHoraSalida = (fechaSql != null) ? fechaSql.toLocalDateTime() : null;
        TamanoAvion tamanoAvion = TamanoAvion.valueOf(rs.getString("tamano_avion"));
        double precioBase = rs.getDouble("precio_base");

        return new Vuelo(codigoVuelo, origen, destino, fechaHoraSalida, tamanoAvion, precioBase);
    }

    @Override
    public void agregar(Vuelo vuelo) {
        Validador.validarObjetoObligatorio(vuelo, "Vuelo");

        String sql = "INSERT INTO vuelo (codigo_vuelo, origen, destino, fecha_hora_salida, tamano_avion, precio_base) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, vuelo.getCodigoVuelo());
            ps.setString(2, vuelo.getOrigen());
            ps.setString(3, vuelo.getDestino());
            ps.setTimestamp(4, Timestamp.valueOf(vuelo.getFechaHoraSalida()));
            ps.setString(5, vuelo.getTamanoAvion().name());
            ps.setDouble(6, vuelo.getPrecioBase());

            ps.executeUpdate();
            vuelos.add(vuelo);

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Ya existe un vuelo registrado con el código: " + vuelo.getCodigoVuelo(), e);
            }
            throw new RuntimeException("Error al guardar vuelo en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminar(Vuelo vuelo) {
        if (vuelo == null) {
            return false;
        }
        String sql = "DELETE FROM vuelo WHERE codigo_vuelo = ?";

        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, vuelo.getCodigoVuelo());
            int filas = ps.executeUpdate();
            if (filas > 0) {
                vuelos.remove(vuelo);
                return true;
            }
            return false;

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar vuelo en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Vuelo> listar() {
        return Collections.unmodifiableList(vuelos);
    }

    @Override
    public Iterator<Vuelo> iterator() {
        return Collections.unmodifiableList(vuelos).iterator();
    }
}
