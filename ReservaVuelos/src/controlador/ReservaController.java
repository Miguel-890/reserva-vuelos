package controlador;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import modelo.Boleta;
import modelo.EstadoReserva;
import modelo.MetodoPago;
import modelo.Pago;
import modelo.Pasajero;
import modelo.Reserva;
import modelo.Rol;
import modelo.Usuario;
import modelo.Vuelo;
import repositorio.Repositorio;
import utilidades.Validador;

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

        return reservas.listar().stream()
                .filter(actual -> actual.getCodigoReserva().equalsIgnoreCase(buscado))
                .findFirst()
                .orElse(null);
    }

    private Pago buscarPagoPorCodigo(String pagoPorCodigo) {
        if (pagoPorCodigo == null) {
            return null;
        }
        String buscado = pagoPorCodigo.trim();

        return pagos.listar().stream()
                .filter(actual -> actual.getCodigoPago().equalsIgnoreCase(buscado))
                .findFirst()
                .orElse(null);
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

    public List<Reserva> listarReservas(Usuario ejecutor) {
        Validador.validarObjetoObligatorio(ejecutor, "Usuario");

        Predicate<Reserva> filtro = switch (ejecutor.obtenerRol()) {
            case AGENTE_VENTAS -> reserva -> true;
            case PASAJERO -> reserva -> reserva.getPasajero().getId() == ejecutor.getId();
            default -> throw new SecurityException("Acceso denegado");
        };

        return reservas.listar().stream()
                .filter(filtro)
                .toList();
    }

    public Boleta emitirBoleta(Usuario ejecutor, String codigoPago) {
        Validador.validarObjetoObligatorio(ejecutor, "Usuario");

        Pago pago = buscarPagoPorCodigo(codigoPago);
        if (pago == null) {
            throw new NoSuchElementException("Codigo Pago inexistente");
        }
        exigirPuedeOperar(ejecutor, pago.getReserva());
        return pago.generarBoleta();
    }

    public Pago buscarPagoDeReserva(Usuario ejecutor, String codigoReserva) {
        Validador.validarObjetoObligatorio(ejecutor, "Usuario");

        Reserva reserva = buscarPorCodigo(codigoReserva);
        if (reserva == null) {
            throw new NoSuchElementException("Reserva inexistente");
        }

        exigirPuedeOperar(ejecutor, reserva);

        Iterator<Pago> it = pagos.iterator();
        while (it.hasNext()) {
            Pago actual = it.next();
            if (actual.getReserva() == reserva) {
                return actual;
            }
        }

        return null;
    }

    public Map<String, Double> calcularTotalRecaudadoPorVuelo(Usuario ejecutor) {
        Validador.validarObjetoObligatorio(ejecutor, "Usuario");
        if (ejecutor.obtenerRol() != Rol.AGENTE_VENTAS && ejecutor.obtenerRol() != Rol.ADMINISTRADOR) {
            throw new SecurityException("Acceso denegado");
        }

        return reservas.listar().stream()
                .filter(reserva -> reserva.getEstado() == EstadoReserva.PAGADA)
                .collect(Collectors.groupingBy(
                        reserva -> reserva.getVuelo().getCodigoVuelo(),
                        Collectors.summingDouble(Reserva::calcularTotal)
                ));
    }
}