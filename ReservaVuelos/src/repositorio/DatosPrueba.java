package repositorio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import modelo.Administrador;
import modelo.AgenteVentas;
import modelo.NivelAcceso;
import modelo.Pasajero;
import modelo.TamanoAvion;
import modelo.TipoDocumento;
import modelo.Usuario;
import modelo.Vuelo;

public class DatosPrueba {

    public static void cargarUsuarios(Repositorio<Usuario> usuarios) {
        usuarios.agregar(new Pasajero("Ana", "", "Perez", "Soto",
                TipoDocumento.DNI, "10000001", "pasajero.prueba@correo.com", "Clave-Pasajero-1",
                "Peruana", LocalDate.of(2000, 5, 20)));

        usuarios.agregar(new AgenteVentas("Luis", "", "Rojas", "",
                TipoDocumento.DNI, "10000002", "agente.prueba@correo.com", "Clave-Agente-1"));

        usuarios.agregar(new Administrador("Carla", "", "Diaz", "",
                TipoDocumento.DNI, "10000003", "admin.prueba@correo.com", "Clave-Admin-1",
                NivelAcceso.TOTAL));
    }

    public static void cargarVuelos(Repositorio<Vuelo> vuelos) {
        vuelos.agregar(new Vuelo("Lima", "Cusco", LocalDateTime.now().plusDays(10), TamanoAvion.PEQUENO, 20));
        vuelos.agregar(new Vuelo("Lima", "Arequipa", LocalDateTime.now().plusDays(15), TamanoAvion.MEDIANO, 100));
        vuelos.agregar(new Vuelo("Cusco", "Lima", LocalDateTime.now().plusDays(20), TamanoAvion.GRANDE, 800));
    }
}
