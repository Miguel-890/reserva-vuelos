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

        this.pasajero = Validador.validarObjetoObligatorio(pasajero, "Pasajero");
        this.vuelo = Validador.validarObjetoObligatorio(vuelo, "Vuelo");
        this.codigoReserva = "RE-" + String.format("%04d", ++contadorReservas);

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

    public boolean seleccionarAsiento(String numeroAsiento) {
        if (estado != EstadoReserva.PENDIENTE) {
            throw new IllegalStateException("Solo se pueden agregar asientos a reservas pendientes");
        }

        DetalleReserva detalle = new DetalleReserva(numeroAsiento, vuelo.getPrecioBase());

        if (!vuelo.reservarAsiento(numeroAsiento)) {
            return false;
        }

        detalles.add(detalle);
        return true;
    }

    public double calcularTotal() {
        double total = 0;
        for (DetalleReserva detalle : detalles) {
            total += detalle.getPrecio();
        }
        return total;
    }

    public boolean confirmar() {
        if (estado == EstadoReserva.PENDIENTE && !detalles.isEmpty()) {
            estado = EstadoReserva.CONFIRMADA;
            return true;
        }
        return false;
    }

    public boolean cancelar() {
        if (estado == EstadoReserva.CANCELADA || estado == EstadoReserva.PAGADA) {
            return false;
        }
        if (!vuelo.permiteCancelacionReserva()) {
            return false;
        }
        for (DetalleReserva detalle : detalles) {
            vuelo.liberarAsiento(detalle.getNumeroAsiento());
        }
        estado = EstadoReserva.CANCELADA;
        return true;
    }

    void marcarComoPagada() {
        if (estado != EstadoReserva.CONFIRMADA) {
            throw new IllegalStateException("Solo se puede pagar una reserva confirmada");
        }
        estado = EstadoReserva.PAGADA;
    }
}
