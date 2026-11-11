package utilidades;

import java.util.regex.Pattern;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Validador {

    private static final Pattern CORREO
            = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}");

    private Validador() { //Clase de Utilidades: No tiene que ser instanciada
    }

    public static String validarAtributoObligatorio(String valor, String nombreAtributo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El campo: " + nombreAtributo + " no puede ser nulo ni vacío");
        }
        return valor.trim();
    }

    public static String validarAtributoOpcional(String valor) {
        return valor == null ? "" : valor.trim();
    }

    public static <T> T validarObjetoObligatorio(T valor, String nombreAtributo) {
        if (valor == null) {
            throw new IllegalArgumentException("El campo " + nombreAtributo + " no puede ser nulo");
        }
        return valor;
    }

    public static boolean esCorreoValido(String texto) {
        if (texto == null || texto.length() > 254) {
            return false;
        }
        return CORREO.matcher(texto.trim()).matches();
    }

    public static String exigirCorreoValido(String texto) {
        if (!esCorreoValido(texto)) {
            throw new IllegalArgumentException("El correo no tiene un formato válido");
        }
        return texto.trim().toLowerCase();
    }

    public static void exigirPasswordPresente(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("El campo contraseña no puede ser nulo ni vacío");
        }
    }

    public static LocalDate exigirFechaNoFutura(LocalDate fecha, String nombreCampo) {
        validarObjetoObligatorio(fecha, nombreCampo);
        if (fecha.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " no puede estar en el futuro");
        }
        return fecha;
    }

    public static LocalDateTime exigirFechaHoraFutura(LocalDateTime fecha, String nombreCampo) {
        validarObjetoObligatorio(fecha, nombreCampo);
        if (fecha.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " no puede estar en el pasado");
        }
        return fecha;
    }

    public static double validarPositivo(double valor, String nombreCampo) {
        if (valor <= 0) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " no debe de ser negativo o igual a 0");
        }

        if (Double.isNaN(valor) || Double.isInfinite(valor)) {
            throw new IllegalArgumentException("El campo " + nombreCampo + "No puede ser Nan");
        }
        return valor;
    }

}
