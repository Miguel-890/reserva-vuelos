package reservavuelos;

import controlador.LoginController;
import java.time.LocalDateTime;
import java.util.List;
import modelo.Administrador;
import modelo.NivelAcceso;
import modelo.Rol;
import modelo.TamanoAvion;
import modelo.TipoDocumento;
import modelo.Usuario;
import modelo.Vuelo;
import repositorio.Repositorio;
import repositorio.RepositorioUsuarioMySQL;
import repositorio.RepositorioVueloMySQL;

/**
 * Pruebas contra MySQL. Se ejecuta en DOS corridas separadas (JVM distinta),
 * porque los contadores static de Usuario y Vuelo solo se reinician al cerrar
 * el programa de verdad:
 *
 *   Corrida 1: argumento "1"  -> guarda datos y prueba duplicado/bloqueo/desbloqueo
 *   Corrida 2: argumento "2"  -> recarga desde MySQL y verifica correlativos
 */
public class PruebasControlBD {

    private static int fallos = 0;

    public static void main(String[] args) {
        String fase = args.length > 0 ? args[0] : "1";
        if (fase.equals("2")) {
            fase2();
        } else {
            fase1();
        }
        System.out.println();
        System.out.println(fallos == 0 ? "== TODO OK ==" : "== FALLARON " + fallos + " VERIFICACION(ES) ==");
    }

    // ---------------------------------------------------------------- FASE 1
    private static void fase1() {
        System.out.println("=== FASE 1: guardar y probar reglas ===");

        Repositorio<Usuario> repoU = new RepositorioUsuarioMySQL();
        RepositorioVueloMySQL repoV = new RepositorioVueloMySQL();
        LoginController login = new LoginController(repoU);

        String s = String.valueOf(System.currentTimeMillis());
        String clave = "Clave123*";

        // Guardar usuarios
        String correo1 = "bd.admin1." + s + "@prueba.com";
        String correo2 = "bd.admin2." + s + "@prueba.com";
        Administrador admin1 = nuevoAdmin(correo1, clave, "1" + s);
        Administrador admin2 = nuevoAdmin(correo2, clave, "2" + s);
        login.registrar(admin1);
        login.registrar(admin2);
        System.out.println("Guardados: id " + admin1.getId() + " y id " + admin2.getId());

        // Guardar vuelo
        Vuelo v = new Vuelo("Lima", "Cusco", LocalDateTime.now().plusDays(10), TamanoAvion.values()[0], 250.0);
        repoV.agregar(v);
        System.out.println("Vuelo guardado: " + v.getCodigoVuelo());

        // Correo duplicado (mismo correo con otras mayúsculas)
        try {
            login.registrar(nuevoAdmin(correo1.toUpperCase(), clave, "3" + s));
            check("Rechaza correo duplicado", false);
        } catch (IllegalArgumentException e) {
            check("Rechaza correo duplicado -> \"" + e.getMessage() + "\"", true);
        }

        // Bloqueo a los 5 intentos
        for (int i = 1; i <= 4; i++) {
            login.iniciarSesion(correo1, "incorrecta");
        }
        check("Tras 4 fallos NO está bloqueado", !admin1.isCuentaBloqueada());
        login.iniciarSesion(correo1, "incorrecta");
        check("Tras 5 fallos SÍ está bloqueado", admin1.isCuentaBloqueada());
        check("Bloqueado rechaza la clave correcta", login.iniciarSesion(correo1, clave) == null);

        // Desbloqueo solo como Administrador
        Usuario pasajero = new Usuario("Pepe", "", "Perez", "", TipoDocumento.values()[0],
                "9" + s, "bd.pas." + s + "@prueba.com", clave) {
            @Override
            public Rol obtenerRol() {
                return Rol.PASAJERO;
            }
        };
        try {
            login.desbloquear(correo1, pasajero);
            check("No-admin NO puede desbloquear", false);
        } catch (SecurityException e) {
            check("No-admin NO puede desbloquear", admin1.isCuentaBloqueada());
        }
        login.desbloquear(correo1, admin2);
        check("Administrador SÍ desbloquea", !admin1.isCuentaBloqueada());
        check("Tras desbloquear entra con la clave correcta", login.iniciarSesion(correo1, clave) != null);

        System.out.println();
        System.out.println("Ahora cierra y ejecuta la FASE 2 (argumento \"2\").");
    }

    // ---------------------------------------------------------------- FASE 2
    private static void fase2() {
        System.out.println("=== FASE 2: recarga desde MySQL tras reinicio ===");

        Repositorio<Usuario> repoU = new RepositorioUsuarioMySQL();
        RepositorioVueloMySQL repoV = new RepositorioVueloMySQL();
        LoginController login = new LoginController(repoU);

        List<Usuario> usuarios = repoU.listar();
        List<Vuelo> vuelos = repoV.listar();
        check("Usuarios recargados (" + usuarios.size() + ")", !usuarios.isEmpty());
        check("Vuelos recargados (" + vuelos.size() + ")", !vuelos.isEmpty());

        int maxId = 0;
        for (Usuario u : usuarios) {
            maxId = Math.max(maxId, u.getId());
        }
        int maxCodigo = 0;
        for (Vuelo v : vuelos) {
            maxCodigo = Math.max(maxCodigo, Integer.parseInt(v.getCodigoVuelo().substring(3)));
        }

        String s = String.valueOf(System.currentTimeMillis());
        Administrador nuevo = nuevoAdmin("bd.fase2." + s + "@prueba.com", "Clave123*", "4" + s);
        login.registrar(nuevo);
        check("ID correlativo: esperado " + (maxId + 1) + ", obtenido " + nuevo.getId(),
                nuevo.getId() == maxId + 1);

        Vuelo v = new Vuelo("Lima", "Arequipa", LocalDateTime.now().plusDays(12), TamanoAvion.values()[0], 180.0);
        String esperado = "VU-" + String.format("%04d", maxCodigo + 1);
        repoV.agregar(v);
        check("Código correlativo: esperado " + esperado + ", obtenido " + v.getCodigoVuelo(),
                v.getCodigoVuelo().equals(esperado));
    }

    // --------------------------------------------------------------- AYUDAS
    private static Administrador nuevoAdmin(String correo, String clave, String documento) {
        return new Administrador("Prueba", "", "Admin", "", TipoDocumento.values()[0],
                documento, correo, clave, NivelAcceso.TOTAL);
    }

    private static void check(String descripcion, boolean ok) {
        System.out.println((ok ? "[OK]    " : "[FALLO] ") + descripcion);
        if (!ok) {
            fallos++;
        }
    }
}