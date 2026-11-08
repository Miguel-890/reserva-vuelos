package modelo;

import java.time.LocalDate;
import java.time.Period;

public class Pasajero extends Usuario {

    private String nacionalidad;
    private LocalDate fechaNacimiento;

    public Pasajero(String primerNombre, String segundoNombre, String primerApellido, String segundoApellido,
            TipoDocumento tipoDocumento, String numeroDocumento, String correo, String passwordPlana,
            String nacionalidad, LocalDate fechaNacimiento) {
        super(primerNombre, segundoNombre, primerApellido, segundoApellido, tipoDocumento, numeroDocumento,
                correo, passwordPlana);

        if (nacionalidad == null || nacionalidad.isBlank()) {
            throw new IllegalArgumentException("Error la nacionalidad no puede ser nula o estar vacia");
        }

        if (fechaNacimiento == null) {
            throw new IllegalArgumentException("Error la fecha de nacimiento no puede ser nula");
        }

        if (fechaNacimiento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Error La fecha de nacimiento no puede ser futura");
        }

        this.nacionalidad = nacionalidad;
        this.fechaNacimiento = fechaNacimiento;
    }

    public int getEdad() {
        LocalDate hoy = LocalDate.now();
        Period periodo = Period.between(this.fechaNacimiento, hoy);
        return periodo.getYears();
    }

}
