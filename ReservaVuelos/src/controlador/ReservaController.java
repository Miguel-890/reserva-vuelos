package controlador;

import java.util.Iterator;
import java.util.NoSuchElementException;
import modelo.MetodoPago;
import utilidades.Validador;
import modelo.Pago;
import modelo.Pasajero;
import modelo.Reserva;
import modelo.Usuario;
import modelo.Vuelo;
import repositorio.Repositorio;

public class ReservaController {

    private final Repositorio<Reserva> reservas;
    private final Repositorio<Pago> pagos;

    public ReservaController(Repositorio<Reserva> reserva, Repositorio<Pago> pago) {
        this.reservas = Validador.validarObjetoObligatorio(reserva, "Reserva");
        this.pagos = Validador.validarObjetoObligatorio(pago, "Pago");
    }

    private Reserva buscarPorCodigo(String codigoReserva) {
        if (codigoReserva == null) {
            return null;
        }
        String buscado = codigoReserva.trim();

        Iterator<Reserva> it = reservas.iterator();
        while (it.hasNext()) {
            Reserva actual = it.next();
            if (actual.getCodigoReserva().equalsIgnoreCase(buscado)) {
                return actual;
            }
        }
        return null;
    }

    private void exigirPuedeOperar(Usuario ejecutor, Reserva reserva) {
        Validador.validarObjetoObligatorio(ejecutor, "Usuario");
        Validador.validarObjetoObligatorio(reserva, "Reserva");

        switch (ejecutor.obtenerRol()) {
            case AGENTE_VENTAS:
                return;

            case PASAJERO:
                if (reserva.getPasajero().getId() == ejecutor.getId()) {
                    return;
                }
                break;
            default:
                break;
        }
        throw new SecurityException("Acceso denegado");
    }

    public Reserva crearReserva(Usuario ejecutor, Pasajero pasajero, Vuelo vuelo) {
        Validador.validarObjetoObligatorio(ejecutor, "Usuario");
        Validador.validarObjetoObligatorio(pasajero, "Pasajero");
        Validador.validarObjetoObligatorio(vuelo, "Vuelo");

        switch (ejecutor.obtenerRol()) {
            case AGENTE_VENTAS:
                break;
            case PASAJERO:
                if (pasajero.getId() != ejecutor.getId()) {
                    throw new SecurityException("Un pasajero solo puede crear su propia reserva");
                }
                break;
            default:
                throw new SecurityException("Acceso denegado");
        }
        Reserva nuevo = new Reserva(pasajero, vuelo);
        reservas.agregar(nuevo);
        return nuevo;
    }

    public boolean seleccionarAsiento(Usuario ejecutor, String codigoReserva, String numeroAsiento) {
        Validador.validarObjetoObligatorio(ejecutor, "Usuario");

        Reserva reserva = buscarPorCodigo(codigoReserva);
        if (reserva == null) {
            return false;
        }
        exigirPuedeOperar(ejecutor, reserva);
        return reserva.seleccionarAsiento(numeroAsiento);
    }

    public boolean confirmarReserva(Usuario ejecutor, String codigoReserva) {
        Validador.validarObjetoObligatorio(ejecutor, "Usuario");

        Reserva reserva = buscarPorCodigo(codigoReserva);

        if (reserva == null) {
            return false;
        }
        exigirPuedeOperar(ejecutor, reserva);
        return reserva.confirmar();
    }

    public boolean cancelarReserva(Usuario ejecutor, String codigoReserva) {
        Validador.validarObjetoObligatorio(ejecutor, "Usuario");

        Reserva reserva = buscarPorCodigo(codigoReserva);
        if (reserva == null) {
            return false;
        }

        exigirPuedeOperar(ejecutor, reserva);
        return reserva.cancelar();
    }

    public Pago pagarReserva(Usuario ejecutor, String codigoReserva, double monto, MetodoPago metodo) {
        Validador.validarObjetoObligatorio(ejecutor, "Usuario");

        Reserva reserva = buscarPorCodigo(codigoReserva);
        if (reserva == null) {
            throw new NoSuchElementException("Reserva no encontrada");
        }
        
        exigirPuedeOperar(ejecutor, reserva);
        
        Pago pago = new Pago(reserva, monto, metodo);
        pagos.agregar(pago);
        return pago;
    }

}
