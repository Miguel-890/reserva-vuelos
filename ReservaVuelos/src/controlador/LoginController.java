package controlador;

import utilidades.Validador;
import java.util.Iterator;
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
