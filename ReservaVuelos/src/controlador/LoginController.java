package controlador;

import utilidades.Validador;
import java.util.Iterator;
import modelo.Rol;
import modelo.Usuario;
import repositorio.Repositorio;

public class LoginController {

    private final Repositorio<Usuario> usuarios;

    public LoginController(Repositorio<Usuario> usuarios) {
        this.usuarios = Validador.validarObjetoObligatorio(usuarios, "Usuarios");
    }

    public Usuario iniciarSesion(String correo, String password) {
        Usuario encontrado = buscarPorCorreo(correo);
        if (encontrado == null) {
            return null;
        }
        if (encontrado.iniciarSesion(password)) {
            return encontrado;
        }
        return null;
    }

    public boolean existeCorreo(String correo) {
        return buscarPorCorreo(correo) != null;
    }

    public void registrar(Usuario nuevo) {
        Validador.validarObjetoObligatorio(nuevo, "Usuario");

        if (existeCorreo(nuevo.getCorreo())) {
            throw new IllegalArgumentException(
                    "El correo " + nuevo.getCorreo() + " ya está registrado");
        }

        try {
            usuarios.agregar(nuevo);
        } catch (IllegalArgumentException e) {
            String detalle = e.getMessage() == null ? "" : e.getMessage();
            if (detalle.toLowerCase().contains("correo")) {
                throw new IllegalArgumentException(
                        "El correo " + nuevo.getCorreo() + " ya está registrado", e);
            }
            throw new IllegalArgumentException("No se pudo registrar: " + detalle, e);
        }
    }

    public void desbloquear(String correo, Usuario actor) {
        if (actor == null || actor.obtenerRol() != Rol.ADMINISTRADOR) {
            throw new SecurityException("Solo un administrador puede desbloquear cuentas");
        }
        Usuario objetivo = buscarPorCorreo(correo);
        if (objetivo == null) {
            throw new IllegalArgumentException("No existe un usuario con ese correo");
        }
        objetivo.desbloquear();
    }

    private Usuario buscarPorCorreo(String correo) {
        if (correo == null) {
            return null;
        }
        String buscado = correo.trim().toLowerCase();

        Iterator<Usuario> it = usuarios.iterator();
        while (it.hasNext()) {
            Usuario actual = it.next();
            if (actual.getCorreo().equals(buscado)) {
                return actual;
            }
        }
        return null;
    }
}
