package modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Iterator;

import utilidades.Validador;

public class Vuelo implements Iterable<Asiento> {

    private static int contadorVuelos = 0;
    private final String codigoVuelo;

    private final String origen;
    private final String destino;

    private final LocalDateTime fechaHoraSalida;

    private final TamanoAvion tamanoAvion;

    private ArrayList<Asiento> asientos = new ArrayList<>();

    public Vuelo(String origen, String destino, LocalDateTime fechaHoraSalida, TamanoAvion tamanoAvion) {
        this.origen = Validador.validarAtributoObligatorio(origen, "Origen del vuelo");
        this.destino = Validador.validarAtributoObligatorio(destino, "Destino del vuelo");

        if (this.origen.equalsIgnoreCase(this.destino)) {
            throw new IllegalArgumentException("El origen y el destino no pueden ser iguales");
        }

        this.fechaHoraSalida = Validador.exigirFechaHoraFutura(fechaHoraSalida, "Fecha y hora de Salida");
        this.tamanoAvion = Validador.validarObjetoObligatorio(tamanoAvion, "Tamaño del Avion");

        for (int fila = 1; fila <= this.tamanoAvion.getFilas(); fila++) {
            for (int col = 0; col < this.tamanoAvion.getColumnas(); col++) {
                char letra = (char) ('A' + col);
                this.asientos.add(new Asiento("" + fila + letra));
            }
        }

        this.codigoVuelo = "VU-" + String.format("%04d", ++contadorVuelos);
    }

    public String getCodigoVuelo() {
        return codigoVuelo;
    }

    public String getOrigen() {
        return origen;
    }

    public String getDestino() {
        return destino;
    }

    public LocalDateTime getFechaHoraSalida() {
        return fechaHoraSalida;
    }

    public TamanoAvion getTamanoAvion() {
        return tamanoAvion;
    }

    public List<Asiento> getAsientos() {
        return Collections.unmodifiableList(asientos);
    }

    @Override
    public Iterator<Asiento> iterator() {
        return Collections.unmodifiableCollection(asientos).iterator();
    }

    private Asiento buscarPorAsiento(String asiento) {
        Iterator<Asiento> it = asientos.iterator();

        while (it.hasNext()) {
            Asiento actual = it.next();
            if (actual.getNumeroAsiento().equalsIgnoreCase(asiento)) {
                return actual;
            }
        }
        return null;
    }

    private Asiento buscarPorNumero(String numeroAsiento) {
        if (numeroAsiento == null) {
            return null;
        }
        String buscado = numeroAsiento.trim();

        Iterator<Asiento> it = asientos.iterator();
        while (it.hasNext()) {
            Asiento actual = it.next();
            if (actual.getNumeroAsiento().equalsIgnoreCase(buscado)) {
                return actual;
            }
        }
        return null;
    }

    public boolean reservarAsiento(String numeroAsiento) {
        Asiento asiento = buscarPorNumero(numeroAsiento);
        if (asiento == null) {
            return false;
        }
        return asiento.reservar();
    }

    public boolean liberarAsiento(String numeroAsiento) {
        Asiento asiento = buscarPorNumero(numeroAsiento);
        if (asiento == null) {
            return false;
        }
        asiento.liberar();
        return true;
    }
}
