package modelo;

import utilidades.Validador;

public record DetalleReserva(String numeroAsiento, double precio) {

    public DetalleReserva {
        numeroAsiento = Validador.validarAtributoObligatorio(numeroAsiento, "Numero de Asiento");
        precio = Validador.validarPositivo(precio, "Precio");
    }
}