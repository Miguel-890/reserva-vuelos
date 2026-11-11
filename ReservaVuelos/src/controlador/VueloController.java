package controlador;

import java.util.Iterator;
import java.util.List;
import modelo.Rol;
import modelo.Usuario;
import modelo.Vuelo;
import repositorio.Repositorio;
import utilidades.Validador;

public class VueloController {

    private final Repositorio<Vuelo> vuelos;

    public VueloController(Repositorio<Vuelo> vuelos) {
        this.vuelos = Validador.validarObjetoObligatorio(vuelos, "Repositorio de vuelos");
    }

    private void exigirAdministrador(Usuario usuario) {
        Validador.validarObjetoObligatorio(usuario, "Usuario");
        if (usuario.obtenerRol() != Rol.ADMINISTRADOR) {
            throw new SecurityException("Acceso denegado: se requiere el rol de administrador");
        }
    }

    public List<Vuelo> listarVuelos(Usuario ejecutor) {
        Validador.validarObjetoObligatorio(ejecutor, "Usuario");
        return vuelos.listar();
    }

    public void crearVuelo(Vuelo vuelo, Usuario ejecutor) {
        exigirAdministrador(ejecutor);
        Validador.validarObjetoObligatorio(vuelo, "Vuelo");
        vuelos.agregar(vuelo);
    }

    public boolean eliminarVuelo(String codigoVuelo, Usuario ejecutor) {
        exigirAdministrador(ejecutor);
        Vuelo encontrado = buscarPorCodigo(codigoVuelo);

        if (encontrado == null || !encontrado.puedeEliminarse()) {
            return false;
        }

        return vuelos.eliminar(encontrado);
    }

    private Vuelo buscarPorCodigo(String codigoVuelo) {
        if (codigoVuelo == null) {
            return null;
        }
        String buscado = codigoVuelo.trim();

        Iterator<Vuelo> it = vuelos.iterator();
        while (it.hasNext()) {
            Vuelo actual = it.next();
            if (actual.getCodigoVuelo().equalsIgnoreCase(buscado)) {
                return actual;
            }
        }
        return null;
    }
}
