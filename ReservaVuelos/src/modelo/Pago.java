package modelo;

import java.time.LocalDateTime;

import utilidades.Validador;

public class Pago {

    private static final double TOLERANCIA = 0.01;
    private static int contadorPagos = 0;
    private final String codigoPago;

    private final Reserva reserva;
    private final double monto;
    private final MetodoPago metodoPago;
    private final LocalDateTime fechaPago;

    private Boleta boleta;

    public Pago(Reserva reserva, double monto, MetodoPago metodoPago) {
        this.reserva = Validador.validarObjetoObligatorio(reserva, "Reserva");
        this.metodoPago = Validador.validarObjetoObligatorio(metodoPago, "Metodo de Pago");

        if (reserva.getEstado() != EstadoReserva.CONFIRMADA) {
            throw new IllegalStateException("Solo se puede pagar una reserva Confirmada");
        }

        if (reserva.getVuelo().haPartido()) {
            throw new IllegalStateException("No se puede pagar un Vuelo que ya partio");
        }

        double total = reserva.calcularTotal();
        if (total <= 0) {
            throw new IllegalStateException("La reserva no tiene detalles que pagar");
        }
        if (Double.isNaN(monto) || Math.abs(monto - total) > TOLERANCIA) {
            throw new IllegalArgumentException("El monto debe ser igual al total de la reserva: "
                    + String.format("%.2f", total));
        }
        this.monto = total;

        this.fechaPago = LocalDateTime.now();
        this.codigoPago = "PG-" + String.format("%04d", ++contadorPagos);
        reserva.marcarComoPagada();
    }

    public String getCodigoPago() {
        return codigoPago;
    }

    public Reserva getReserva() {
        return reserva;
    }

    public double getMonto() {
        return monto;
    }

    public MetodoPago getMetodoPago() {
        return metodoPago;
    }

    public LocalDateTime getFechaPago() {
        return fechaPago;
    }

    public Boleta getBoleta() {
        return boleta;
    }

    public boolean tieneBoleta() {
        return boleta != null;
    }

    public Boleta generarBoleta() {
        if (boleta == null) {
            boleta = new Boleta(this);
        }
        return boleta;
    }
}
