package modelo;

import utilidades.Validador;

public class Asiento {

    private final String numeroAsiento;
    private boolean disponible = true;

    public Asiento(String numeroAsiento) {
        this.numeroAsiento = Validador.validarAtributoObligatorio(numeroAsiento, "Numero de Asiento");
    }

    public String getNumeroAsiento() {
        return numeroAsiento;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public boolean reservar() {

        if (this.disponible) {
            this.disponible = false;
            return true;
        }
        return false;
    }

    public void liberar() {
        this.disponible = true;
    }

}
