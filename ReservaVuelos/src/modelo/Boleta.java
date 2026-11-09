package modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import utilidades.Validador;

public class Boleta {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static int contadorBoletas = 0;
    private final String numeroBoleta;

    private final Pago pago;
    private final LocalDateTime fechaEmision;

    public Boleta(Pago pago) {
        this.pago = Validador.validarObjetoObligatorio(pago, "Pago");
        this.fechaEmision = LocalDateTime.now();
        this.numeroBoleta = "B-" + String.format("%04d", ++contadorBoletas);
    }

    public String getNumeroBoleta() {
        return numeroBoleta;
    }

    public Pago getPago() {
        return pago;
    }

    public LocalDateTime getFechaEmision() {
        return fechaEmision;
    }

    public double getMontoTotal() {
        return pago.getMonto();
    }

    // Devuelve el texto de la boleta; quien la llame decide si lo imprime o lo muestra
    public String generarComprobante() {
        Pasajero pasajero = pago.getReserva().getPasajero();
        Vuelo vuelo = pago.getReserva().getVuelo();

        StringBuilder sb = new StringBuilder();
        sb.append("========== BOLETA ").append(numeroBoleta).append(" ==========\n");
        sb.append("Emitida:    ").append(fechaEmision.format(FORMATO_FECHA)).append("\n");
        sb.append("Pasajero:   ").append(pasajero.getNombreCompleto()).append("\n");
        sb.append("Vuelo:      ").append(vuelo.getCodigoVuelo()).append("  ")
                .append(vuelo.getOrigen()).append(" -> ").append(vuelo.getDestino()).append("\n");
        sb.append("Salida:     ").append(vuelo.getFechaHoraSalida().format(FORMATO_FECHA)).append("\n");
        sb.append("Pago:       ").append(pago.getCodigoPago()).append(" (").append(pago.getMetodoPago()).append(")\n");
        sb.append("TOTAL:      S/ ").append(String.format("%.2f", pago.getMonto())).append("\n");
        return sb.toString();
    }
}
