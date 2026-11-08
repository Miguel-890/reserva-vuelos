package modelo;

public class Administrador extends Usuario {

    private NivelAcceso nivelAcceso;

    public Administrador(String primerNombre, String segundoNombre, String primerApellido,
            String segundoApellido, TipoDocumento tipoDocumento, String numeroDocumento, String correo,
            String passwordPlana, NivelAcceso nivelAcceso) {
        super(primerNombre, segundoNombre, primerApellido, segundoApellido, tipoDocumento, numeroDocumento,
                correo, passwordPlana);

        if (nivelAcceso == null) {
            throw new IllegalArgumentException("El nivel acceso no puede ser nulo");
        }
        this.nivelAcceso = nivelAcceso;
    }

    public String getCodigoAdministrador() {
        return "ADM-" + getId();
    }

}
