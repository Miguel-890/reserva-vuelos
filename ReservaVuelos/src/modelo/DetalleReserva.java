package modelo;

import utilidades.Validador;

public class DetalleReserva {

    private final String numeroAsiento;
    private final double precio;

    DetalleReserva(String numeroAsiento, double precio) {
        this.numeroAsiento = Validador.validarAtributoObligatorio(numeroAsiento, "Numero de Asiento");
        this.precio = Validador.validarPositivo(precio, "Precio");
    }

    public String getNumeroAsiento() {
        return numeroAsiento;
    }

    public double getPrecio() {
        return precio;
    }
}
