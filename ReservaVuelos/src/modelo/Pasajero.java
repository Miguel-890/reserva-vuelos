package modelo;

import java.time.LocalDate;
import java.time.Period;

import utilidades.Validador;

public class Pasajero extends Usuario {

    private String nacionalidad;
    private LocalDate fechaNacimiento;

    public Pasajero(String primerNombre, String segundoNombre, String primerApellido, String segundoApellido,
            TipoDocumento tipoDocumento, String numeroDocumento, String correo, String passwordPlana,
            String nacionalidad, LocalDate fechaNacimiento) {
        super(primerNombre, segundoNombre, primerApellido, segundoApellido, tipoDocumento, numeroDocumento,
                correo, passwordPlana);
        this.nacionalidad = Validador.validarAtributoObligatorio(nacionalidad, "Nacionalidad");
        this.fechaNacimiento = Validador.exigirFechaNoFutura(fechaNacimiento, "Fecha de Nacimiento");
    }

    // Reconstrucción desde MySQL
    public Pasajero(int id, String primerNombre, String segundoNombre, String primerApellido, String segundoApellido,
            TipoDocumento tipoDocumento, String numeroDocumento, String correo, String passwordHash,
            int intentosLogin, boolean cuentaBloqueada, String nacionalidad, LocalDate fechaNacimiento) {
        super(id, primerNombre, segundoNombre, primerApellido, segundoApellido, tipoDocumento, numeroDocumento,
                correo, passwordHash, intentosLogin, cuentaBloqueada);
        this.nacionalidad = Validador.validarAtributoObligatorio(nacionalidad, "Nacionalidad");
        this.fechaNacimiento = Validador.exigirFechaNoFutura(fechaNacimiento, "Fecha de Nacimiento");
    }

    public int getEdad() {
        LocalDate hoy = LocalDate.now();
        Period periodo = Period.between(this.fechaNacimiento, hoy);
        return periodo.getYears();
    }

    public String getNacionalidad() {
        return nacionalidad;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    @Override
    public Rol obtenerRol() {
        return Rol.PASAJERO;
    }

}
