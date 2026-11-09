
package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import utilidades.Validador;

public class Reserva {

    private static int contadorReservas = 0;

    private final String codigoReserva;
    private final Pasajero pasajero;
    private final Vuelo vuelo;

    private final ArrayList<DetalleReserva> detalles;
    private EstadoReserva estado;

    public Reserva(Pasajero pasajero, Vuelo vuelo) {

        this.pasajero = Validador.validarObjetoObligatorio(
            pasajero, "Pasajero"
        );

        this.vuelo = Validador.validarObjetoObligatorio(
            vuelo, "Vuelo"
        );

        this.codigoReserva = "RE-" +
            String.format("%04d", ++contadorReservas);

        this.detalles = new ArrayList<>();

        this.estado = EstadoReserva.PENDIENTE;
    }

    public String getCodigoReserva() {
        return codigoReserva;
    }

    public Pasajero getPasajero() {
        return pasajero;
    }

    public Vuelo getVuelo() {
        return vuelo;
    }

    public List<DetalleReserva> getDetalles() {
        return Collections.unmodifiableList(detalles);
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    public void agregarDetalle(DetalleReserva detalle) {

        Validador.validarObjetoObligatorio(
            detalle, "Detalle de Reserva"
        );

        if (estado != EstadoReserva.PENDIENTE) {
            throw new IllegalStateException(
                "Solo se pueden agregar detalles a reservas pendientes"
            );
        }

        detalles.add(detalle);
    }

    public double calcularTotal() {

        double total = 0;

        for (DetalleReserva detalle : detalles) {
            total += detalle.getPrecio();
        }

        return total;
    }

    public void confirmar() {
        if (estado == EstadoReserva.PENDIENTE && !detalles.isEmpty()) {
            estado = EstadoReserva.CONFIRMADA;
        }
    }

    public void cancelar() {
        if (estado != EstadoReserva.CANCELADA) {
            estado = EstadoReserva.CANCELADA;
        }
    }
}
