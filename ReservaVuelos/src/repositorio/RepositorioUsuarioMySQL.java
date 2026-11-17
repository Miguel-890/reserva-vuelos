package repositorio;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import modelo.Administrador;
import modelo.AgenteVentas;
import modelo.NivelAcceso;
import modelo.Pasajero;
import modelo.Rol;
import modelo.TipoDocumento;
import modelo.Usuario;
import utilidades.Conexion;
import utilidades.Validador;

public class RepositorioUsuarioMySQL implements Repositorio<Usuario> {

    private final ArrayList<Usuario> usuarios = new ArrayList<>();

    public RepositorioUsuarioMySQL() {
        cargarDesdeBD();
    }

    private void cargarDesdeBD() {
        usuarios.clear();
        String sql = "SELECT id, rol, primer_nombre, segundo_nombre, primer_apellido, segundo_apellido, "
                   + "tipo_documento, numero_documento, correo, password_hash, intentos_login, "
                   + "cuenta_bloqueada, nacionalidad, fecha_nacimiento, nivel_acceso "
                   + "FROM usuario ORDER BY id ASC";

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                usuarios.add(reconstruirUsuario(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al cargar usuarios desde MySQL: " + e.getMessage(), e);
        }
    }

    private Usuario reconstruirUsuario(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        Rol rol = Rol.valueOf(rs.getString("rol"));
        String primerNombre = rs.getString("primer_nombre");
        String segundoNombre = rs.getString("segundo_nombre");
        String primerApellido = rs.getString("primer_apellido");
        String segundoApellido = rs.getString("segundo_apellido");
        TipoDocumento tipoDoc = TipoDocumento.valueOf(rs.getString("tipo_documento"));
        String numeroDoc = rs.getString("numero_documento");
        String correo = rs.getString("correo");
        String passwordHash = rs.getString("password_hash");
        int intentosLogin = rs.getInt("intentos_login");
        boolean cuentaBloqueada = rs.getBoolean("cuenta_bloqueada");

        switch (rol) {
            case PASAJERO:
                String nacionalidad = rs.getString("nacionalidad");
                Date fechaSql = rs.getDate("fecha_nacimiento");
                LocalDate fechaNac = (fechaSql != null) ? fechaSql.toLocalDate() : null;
                return new Pasajero(id, primerNombre, segundoNombre, primerApellido, segundoApellido,
                        tipoDoc, numeroDoc, correo, passwordHash, intentosLogin, cuentaBloqueada,
                        nacionalidad, fechaNac);

            case AGENTE_VENTAS:
                return new AgenteVentas(id, primerNombre, segundoNombre, primerApellido, segundoApellido,
                        tipoDoc, numeroDoc, correo, passwordHash, intentosLogin, cuentaBloqueada);

            case ADMINISTRADOR:
                String nivelTexto = rs.getString("nivel_acceso");
                NivelAcceso nivel = (nivelTexto != null) ? NivelAcceso.valueOf(nivelTexto) : null;
                return new Administrador(id, primerNombre, segundoNombre, primerApellido, segundoApellido,
                        tipoDoc, numeroDoc, correo, passwordHash, intentosLogin, cuentaBloqueada, nivel);

            default:
                throw new IllegalStateException("Rol no soportado en BD: " + rol);
        }
    }

    @Override
    public void agregar(Usuario usuario) {
        Validador.validarObjetoObligatorio(usuario, "Usuario");

        String sql = "INSERT INTO usuario (id, rol, primer_nombre, segundo_nombre, primer_apellido, "
                   + "segundo_apellido, tipo_documento, numero_documento, correo, password_hash, "
                   + "intentos_login, cuenta_bloqueada, nacionalidad, fecha_nacimiento, nivel_acceso) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, usuario.getId());
            ps.setString(2, usuario.obtenerRol().name());
            ps.setString(3, usuario.getPrimerNombre());
            ps.setString(4, usuario.getSegundoNombre());
            ps.setString(5, usuario.getPrimerApellido());
            ps.setString(6, usuario.getSegundoApellido());
            ps.setString(7, usuario.getTipoDocumento().name());
            ps.setString(8, usuario.getNumeroDocumento());
            ps.setString(9, usuario.getCorreo());
            ps.setString(10, usuario.getPasswordHash());
            ps.setInt(11, usuario.getIntentosLogin());
            ps.setBoolean(12, usuario.isCuentaBloqueada());

            if (usuario instanceof Pasajero) {
                Pasajero p = (Pasajero) usuario;
                ps.setString(13, p.getNacionalidad());
                ps.setDate(14, Date.valueOf(p.getFechaNacimiento()));
                ps.setNull(15, Types.VARCHAR);
            } else if (usuario instanceof Administrador) {
                Administrador a = (Administrador) usuario;
                ps.setNull(13, Types.VARCHAR);
                ps.setNull(14, Types.DATE);
                ps.setString(15, a.getNivelAcceso().name());
            } else {
                ps.setNull(13, Types.VARCHAR);
                ps.setNull(14, Types.DATE);
                ps.setNull(15, Types.VARCHAR);
            }

            ps.executeUpdate();
            usuarios.add(usuario);

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Ya existe un usuario registrado con el correo: " + usuario.getCorreo(), e);
            }
            throw new RuntimeException("Error al guardar usuario en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminar(Usuario usuario) {
        if (usuario == null) {
            return false;
        }
        String sql = "DELETE FROM usuario WHERE id = ?";

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, usuario.getId());
            int filas = ps.executeUpdate();
            if (filas > 0) {
                usuarios.remove(usuario);
                return true;
            }
            return false;

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar usuario en MySQL: " + e.getMessage(), e);
        }
    }

    // Método de apoyo
    public void actualizarEstadoSeguridad(Usuario usuario) {
        Validador.validarObjetoObligatorio(usuario, "Usuario");
        String sql = "UPDATE usuario SET intentos_login = ?, cuenta_bloqueada = ? WHERE id = ?";

        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, usuario.getIntentosLogin());
            ps.setBoolean(2, usuario.isCuentaBloqueada());
            ps.setInt(3, usuario.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar estado de seguridad en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Usuario> listar() {
        return Collections.unmodifiableList(usuarios);
    }

    @Override
    public Iterator<Usuario> iterator() {
        return Collections.unmodifiableList(usuarios).iterator();
    }
}