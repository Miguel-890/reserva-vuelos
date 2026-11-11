package modelo;

import utilidades.Validador;

public class DetalleReserva {

    private final String numeroAsiento;
    private final double precio;

    public DetalleReserva(String numeroAsiento, double precio) {

        this.numeroAsiento = Validador.validarAtributoObligatorio(
                numeroAsiento, "Numero de Asiento"
        );
        if (precio <= 0) {
            throw new IllegalArgumentException(
                    "El precio debe ser mayor a cero"
            );
        }
        this.precio = precio;
    }

    public String getNumeroAsiento() {
        return numeroAsiento;
    }

    public double getPrecio() {
        return precio;
    }
}
