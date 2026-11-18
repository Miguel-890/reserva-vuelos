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

    /**
     * Indica si el correo ya está registrado. Úsalo ANTES de construir el
     * Usuario (new Pasajero(...)) para no gastar un ID correlativo en un
     * registro que va a ser rechazado.
     */
    public boolean existeCorreo(String correo) {
        return buscarPorCorreo(correo) != null;
    }

    /**
     * Registra un usuario rechazando correos duplicados.
     *
     * Capa 1: recorre el repositorio (rápido, mensaje claro).
     * Capa 2: si MySQL rechaza por UNIQUE, el repositorio lanza
     * IllegalArgumentException y aquí se re-lanza con un mensaje para la vista.
     *
     * @throws IllegalArgumentException con un mensaje listo para mostrar
     */
    public void registrar(Usuario nuevo) {
        Validador.validarObjetoObligatorio(nuevo, "Usuario");

        if (existeCorreo(nuevo.getCorreo())) {
            throw new IllegalArgumentException(
                    "El correo " + nuevo.getCorreo() + " ya está registrado");
        }

        try {
            usuarios.agregar(nuevo);
        } catch (IllegalArgumentException e) {
            // Viene del UNIQUE de MySQL (error 1062). Puede ser el correo
            // (carrera entre dos instancias) u otro campo único, p. ej. el documento.
            String detalle = e.getMessage() == null ? "" : e.getMessage();
            if (detalle.toLowerCase().contains("correo")) {
                throw new IllegalArgumentException(
                        "El correo " + nuevo.getCorreo() + " ya está registrado", e);
            }
            throw new IllegalArgumentException("No se pudo registrar: " + detalle, e);
        }
    }

    /**
     * Solo un ADMINISTRADOR puede desbloquear cuentas.
     *
     * @throws SecurityException si quien lo pide no es administrador
     * @throws IllegalArgumentException si el correo no existe
     */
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