package seguridad;

public class SeguridadPassword {

    //--- ETAPA 1 ---
    public String prepararParaGuardar(String passwordPlana) {
        return passwordPlana;
    }

    public boolean verificarCoincidencia(String intentoPassword, String passwordGuardado) {
        if (intentoPassword == null || intentoPassword.isBlank()) {
            return false;
        }
        return intentoPassword.equals(passwordGuardado);
    }

}
