package modelo;

import utilidades.Validador;

public class Administrador extends Usuario {

    private NivelAcceso nivelAcceso;

    public Administrador(String primerNombre, String segundoNombre, String primerApellido,
            String segundoApellido, TipoDocumento tipoDocumento, String numeroDocumento, String correo,
            String passwordPlana, NivelAcceso nivelAcceso) {
        super(primerNombre, segundoNombre, primerApellido, segundoApellido, tipoDocumento, numeroDocumento,
                correo, passwordPlana);

        this.nivelAcceso = Validador.validarObjetoObligatorio(nivelAcceso, "Nivel de Acceso");
    }

    // Reconstrucción desde MySQL
    public Administrador(int id, String primerNombre, String segundoNombre, String primerApellido,
            String segundoApellido, TipoDocumento tipoDocumento, String numeroDocumento, String correo,
            String passwordHash, int intentosLogin, boolean cuentaBloqueada, NivelAcceso nivelAcceso) {
        super(id, primerNombre, segundoNombre, primerApellido, segundoApellido, tipoDocumento, numeroDocumento,
                correo, passwordHash, intentosLogin, cuentaBloqueada);
        this.nivelAcceso = Validador.validarObjetoObligatorio(nivelAcceso, "Nivel de Acceso");
    }

    public String getCodigoAdministrador() {
        return "ADM-" + getId();
    }

    public NivelAcceso getNivelAcceso() {
        return nivelAcceso;
    }

    @Override
    public Rol obtenerRol() {
        return Rol.ADMINISTRADOR;
    }

}
