package utilidades;

import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class Validador {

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

    private static final Pattern CORREO
            = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}");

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

}
