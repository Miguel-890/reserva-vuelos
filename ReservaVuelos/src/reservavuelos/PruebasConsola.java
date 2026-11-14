package reservavuelos;

import controlador.ReservaController;
import controlador.VueloController;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import modelo.*;
import repositorio.RepositorioMemoria;

public class PruebasConsola {

    private static int ok = 0, fallos = 0;

    private static ReservaController ctrl;
    private static VueloController ctrlV;
    private static Vuelo vuelo;
    private static Pasajero ana, luis;
    private static AgenteVentas agente;
    private static Administrador admin;

    private static void verificar(String descripcion, boolean condicion) { //pruebas que devuelven un valor
        if (condicion) {
            ok++;
            System.out.println("OK: " + descripcion);
        } else {
            fallos++;
            System.out.println("FALLO: " + descripcion);
        }
    }

    private static void esperarExcepcion(String descripcion, Runnable accion, Class<? extends Exception> esperada) { //pruebas que lanzan excepcion concreta
        try {
            accion.run();
            fallos++;
            System.out.println("FALLO: " + descripcion + " (no lanzo nada)");
        } catch (Exception e) {
            if (esperada.isInstance(e)) {
                ok++;
                System.out.println("OK: " + descripcion);
            } else {
                fallos++;
                System.out.println("FALLO: " + descripcion + " -> lanzo " + e.getClass().getSimpleName());
            }
        }
    }

    private static boolean asientoOcupado(Vuelo v, String numero) {
        Iterator<Asiento> it = v.iterator();
        while (it.hasNext()) {
            Asiento a = it.next();
            if (a.getNumeroAsiento().equalsIgnoreCase(numero)) {
                return !a.isDisponible();
            }
        }
        throw new NoSuchElementException("No existe el asiento " + numero);
    }

    private static void preparar() {
        ctrl = new ReservaController(new RepositorioMemoria<>(), new RepositorioMemoria<>());
        ctrlV = new VueloController(new RepositorioMemoria<>());

        vuelo = new Vuelo("Lima", "Cusco", LocalDateTime.now().plusDays(2),
                TamanoAvion.PEQUENO, 200.0);

        ana = new Pasajero("Ana", "", "Pérez", "",
                TipoDocumento.DNI, "11111111", "ana@mail.com",
                "Clave123", "Aleman", LocalDate.of(2000, 5, 20));

        luis = new Pasajero("Luis", "", "Gómez", "",
                TipoDocumento.DNI, "22222222", "luis@mail.com", "Clave123",
                "Peruano", LocalDate.of(1998, 3, 10));

        agente = new AgenteVentas("Rosa", "", "Ruiz", "",
                TipoDocumento.DNI, "33333333", "rosa@mail.com", "Clave123");

        admin = new Administrador("Jose", "", "Diaz", "",
                TipoDocumento.DNI, "44444444", "jose@mail.com", "Clave123", NivelAcceso.TOTAL);
    }

    private static void pruebaFlujoFeliz() {
        System.out.println("--- Flujo feliz ---");
        Reserva r = ctrl.crearReserva(ana, ana, vuelo);
        String cod = r.getCodigoReserva();

        boolean sel1 = ctrl.seleccionarAsiento(ana, cod, "2A");
        boolean sel2 = ctrl.seleccionarAsiento(ana, cod, "2B");
        verificar("Selecciona 2 asientos correctamente", sel1 && sel2);

        boolean confirmada = ctrl.confirmarReserva(ana, cod);
        verificar("Confirma la reserva con asientos", confirmada);

        double totalApagar = r.calcularTotal();
        Pago pago = ctrl.pagarReserva(ana, cod, totalApagar, MetodoPago.TARJETA_CREDITO);
        verificar("El pago se registra correctamente", pago != null);

        Boleta boleta1 = ctrl.emitirBoleta(ana, pago.getCodigoPago());
        verificar("Se emite la boleta", boleta1 != null);

        if (boleta1 != null) {
            System.out.println("Comprobante generado: \n" + boleta1.generarComprobante());
        }

        Boleta boleta2 = ctrl.emitirBoleta(ana, pago.getCodigoPago());
        verificar("Pedir la boleta dos veces devuelve la misma instancia", boleta1 == boleta2);
    }

    private static void pruebaCrearReserva() {
        System.out.println("--- crearReserva ---");

        Reserva propia = ctrl.crearReserva(ana, ana, vuelo);
        verificar("Pasajero crea la suya y nace PENDIENTE",
                propia != null && propia.getEstado() == EstadoReserva.PENDIENTE);

        Reserva porAgente = ctrl.crearReserva(agente, luis, vuelo);
        verificar("Agente crea para un pasajero",
                porAgente.getPasajero().getId() == luis.getId());

        esperarExcepcion("Pasajero crea a nombre de otro",
                () -> ctrl.crearReserva(ana, luis, vuelo), SecurityException.class);

        esperarExcepcion("Administrador no puede crear",
                () -> ctrl.crearReserva(admin, ana, vuelo), SecurityException.class);

        esperarExcepcion("Ejecutor null",
                () -> ctrl.crearReserva(null, ana, vuelo), IllegalArgumentException.class);
    }

    private static void pruebaSeleccionarAsiento() {
        System.out.println("--- seleccionarAsiento ---");

        Reserva r = ctrl.crearReserva(ana, ana, vuelo);
        String cod = r.getCodigoReserva();

        verificar("Asiento libre se selecciona", ctrl.seleccionarAsiento(ana, cod, "1A"));
        verificar("Asiento repetido da false", !ctrl.seleccionarAsiento(ana, cod, "1A"));
        verificar("Asiento inexistente da false", !ctrl.seleccionarAsiento(ana, cod, "99Z"));
        verificar("Reserva inexistente da false", !ctrl.seleccionarAsiento(ana, "XX-9999", "1B"));

        verificar("' 1c ' se acepta", ctrl.seleccionarAsiento(ana, cod, " 1c "));
        verificar("El asiento 1C quedó ocupado en el vuelo", asientoOcupado(vuelo, "1C"));

        esperarExcepcion("Pasajero ajeno no puede seleccionar",
                () -> ctrl.seleccionarAsiento(luis, cod, "1D"), SecurityException.class);

        verificar("Confirmar con asientos da true", ctrl.confirmarReserva(ana, cod));
        esperarExcepcion("No se selecciona en reserva confirmada",
                () -> ctrl.seleccionarAsiento(ana, cod, "1E"), IllegalStateException.class);
    }

    private static void pruebaConfirmar() {
        System.out.println("--- Confirmar ---");

        Reserva r = ctrl.crearReserva(ana, ana, vuelo);
        String cod = r.getCodigoReserva();

        verificar("Reseva sin asientos da false", !ctrl.confirmarReserva(ana, cod));

        esperarExcepcion("Pasajero ajeno lanza SecurityException",
                () -> ctrl.confirmarReserva(luis, cod), SecurityException.class);

        ctrl.seleccionarAsiento(ana, cod, "3A");
        verificar("Reserva con un asiento da true", ctrl.confirmarReserva(ana, cod));
    }

    private static void pruebaPagar() {
        System.out.println("--- Pagar ---");
        Reserva r = ctrl.crearReserva(ana, ana, vuelo);
        String cod = r.getCodigoReserva();

        esperarExcepcion("Pagar antes de confirmar lanza IllegalStateException",
                () -> ctrl.pagarReserva(ana, cod, 20.0, MetodoPago.EFECTIVO),
                IllegalStateException.class);

        ctrl.seleccionarAsiento(ana, cod, "4A");
        ctrl.confirmarReserva(ana, cod);

        esperarExcepcion("Pasajero ajeno no puede pagar la reserva lanza SecuriryException",
                () -> ctrl.pagarReserva(luis, cod, 200.0, MetodoPago.YAPE_PLIN),
                SecurityException.class);

        esperarExcepcion("Pagar con un monto incorrecto devuelve IllegalArgumentException",
                () -> ctrl.pagarReserva(ana, cod, 50.0, MetodoPago.EFECTIVO),
                IllegalArgumentException.class);

        ctrl.pagarReserva(ana, cod, r.calcularTotal(), MetodoPago.TARJETA_CREDITO);

        esperarExcepcion("Cliente no puede pagar 2 veces la misma reserva lanza IllegalStateException",
                () -> ctrl.pagarReserva(ana, cod, r.calcularTotal(), MetodoPago.EFECTIVO),
                IllegalStateException.class);
    }

    private static void pruebaCancelar() {
        System.out.println("--- Cancelar ---");
        Reserva r = ctrl.crearReserva(ana, ana, vuelo);
        String cod = r.getCodigoReserva();

        ctrl.seleccionarAsiento(ana, cod, "5A");
        ctrl.confirmarReserva(ana, cod);
        ctrl.pagarReserva(ana, cod, r.calcularTotal(), MetodoPago.TARJETA_DEBITO);

        verificar("Cancelar una reserva pagada da false", !ctrl.cancelarReserva(ana, cod));

        Vuelo vueloUrgente = new Vuelo("Lima", "Arequipa", LocalDateTime.now().plusMinutes(30), TamanoAvion.PEQUENO, 150.0);

        Reserva rUrgente = ctrl.crearReserva(ana, ana, vueloUrgente);
        String codUrgente = rUrgente.getCodigoReserva();
        verificar("Vuelo que sale en 30 min da false", !ctrl.cancelarReserva(ana, codUrgente));

        Reserva rNormal = ctrl.crearReserva(ana, ana, vuelo);
        String codNormal = rNormal.getCodigoReserva();

        ctrl.seleccionarAsiento(ana, codNormal, "3B");
        ctrl.confirmarReserva(ana, codNormal);

        verificar("Cancelar una reserva normal da true", ctrl.cancelarReserva(ana, codNormal));
        verificar("El asiento 3B volvio a quedar libre", !asientoOcupado(vuelo, "3B"));
    }

    private static void pruebaListar() {
        System.out.println("--- Listar ---");
        //CREAMOS 2 PASAJEROS NUEVOS PARA ESTA PRUEBA
        Pasajero diego = new Pasajero("Diego", "", "Sanches", "",
                TipoDocumento.DNI, "55555555", "diego@mail.com",
                "Clave123", "Italiano", LocalDate.of(2005, 5, 20));

        Pasajero carla = new Pasajero("Carla", "", "Montes", "Quispe",
                TipoDocumento.DNI, "66666666", "carla@mail.com", "Clave123",
                "Venezolana", LocalDate.of(1997, 1, 15));

        Reserva rDiego = ctrl.crearReserva(diego, diego, vuelo);

        Reserva rCarla1 = ctrl.crearReserva(carla, carla, vuelo);
        Reserva rCarla2 = ctrl.crearReserva(carla, carla, vuelo);

        List<Reserva> listaDiego = ctrl.listarReservas(diego);
        verificar("Diego solo ve sus propias reservas (1) da true",
                listaDiego.size() == 1 && listaDiego.contains(rDiego));

        List<Reserva> listaCarla = ctrl.listarReservas(carla);
        verificar("Carla solo se sus propias reservas (2) da true",
                listaCarla.size() == 2 && listaCarla.contains(rCarla1) && listaCarla.contains(rCarla2));

        List<Reserva> listaAgente = ctrl.listarReservas(agente);
        verificar("Agente ve todas las reservas del sistema da true",
                listaAgente.size() >= 3 && listaAgente.contains(rDiego) && listaAgente.contains(rCarla1));

        esperarExcepcion("Administrador no puede listar Reservas salta SecurityException",
                () -> ctrl.listarReservas(admin),
                SecurityException.class);

    }

    private static void pruebaNulos() {
        System.out.println("--- Nulos ---");

        esperarExcepcion("seleccionarAsiento con ejecturo null se espera IllegalArgumentException",
                () -> ctrl.seleccionarAsiento(null, "RE-001", "1A"),
                IllegalArgumentException.class);

        esperarExcepcion("confirmarReserva con ejecutor null se espera IllegalArgumentException",
                () -> ctrl.confirmarReserva(null, "RE-0001"),
                IllegalArgumentException.class);

        esperarExcepcion("cancelarReserva con ejecutor null se espera IllegalArgumentException",
                () -> ctrl.cancelarReserva(null, "RE-0001"),
                IllegalArgumentException.class);

        esperarExcepcion("pagarReserva con ejecutor null se espera IllegalArgumentException",
                () -> ctrl.pagarReserva(null, "RE-0001", 200.0, MetodoPago.EFECTIVO),
                IllegalArgumentException.class);

        esperarExcepcion("listarReservas con ejecutor null se espera IllegalArgumentException",
                () -> ctrl.listarReservas(null),
                IllegalArgumentException.class);

        esperarExcepcion("emitirBoleta con ejecutor null se espera IllegalArgumentException",
                () -> ctrl.emitirBoleta(null, "PA-0001"),
                IllegalArgumentException.class);
    }

    private static void pruebaVueloController() {
        System.out.println("--- vueloController ---");
        esperarExcepcion("Pasajero crea vuelo lanza SecurityException",
                () -> ctrlV.crearVuelo(vuelo, ana),
                SecurityException.class);

        ctrlV.crearVuelo(vuelo, admin);
        verificar("Admin no puede eliminar vuelo con asientos reservados da false",
                !ctrlV.eliminarVuelo(vuelo.getCodigoVuelo(), admin));

        verificar("buscarPorCodigo con codigo inexistente devuelve null",
                ctrlV.buscarPorCodigo("VU-9999") == null);
    }

    private static void pruebaUsuario() {
        System.out.println("--- Usuario(Bloqueo por intentos fallidos) ---");
        Usuario usuarioPrueba = new Pasajero("Miguel", "Angel", "Portilla", "Huanca",
                TipoDocumento.DNI, "99999999", "portilla@gmail.com",
                "MIGUEL890", "Peruano", LocalDate.of(2005, Month.JANUARY, 19));

        for (int i = 1; i <= 5; i++) {
            usuarioPrueba.iniciarSesion("ClaveIncorrecta");
        }

        verificar("Cuenta queda bloqueada tras 5 intentos fallidos",
                usuarioPrueba.isCuentaBloqueada());

        verificar("No permite iniciar sesion con clave correcta debido a que esta Bloqueada",
                !usuarioPrueba.iniciarSesion("MIGUEL890"));
    }

    public static void main(String[] args) {
        preparar();

        pruebaFlujoFeliz();
        System.out.println("---------------------------------");

        pruebaCrearReserva();
        System.out.println("---------------------------------");

        pruebaSeleccionarAsiento();
        System.out.println("---------------------------------");

        pruebaConfirmar();
        System.out.println("---------------------------------");

        pruebaPagar();
        System.out.println("---------------------------------");

        pruebaCancelar();
        System.out.println("---------------------------------");

        pruebaListar();
        System.out.println("---------------------------------");

        pruebaNulos();
        System.out.println("---------------------------------");

        pruebaVueloController();
        System.out.println("---------------------------------");

        pruebaUsuario();
        System.out.println("---------------------------------");

        System.out.println("\nOK: " + ok + "  FALLOS: " + fallos);
    }

}
