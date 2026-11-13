package controlador;

import utilidades.Validador;
import modelo.Pago;
import modelo.Reserva;
import repositorio.Repositorio;

public class ReservaController {

    private final Repositorio<Reserva> reservas;
    private final Repositorio<Pago> pagos;

    public ReservaController(Repositorio<Reserva> reserva, Repositorio<Pago> pago) {
        this.reservas = Validador.validarObjetoObligatorio(reserva, "Reserva");
        this.pagos = Validador.validarObjetoObligatorio(pago, "Pago");
    }

}
