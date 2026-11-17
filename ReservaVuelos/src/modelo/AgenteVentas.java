package modelo;

public class AgenteVentas extends Usuario{

    public AgenteVentas(String primerNombre, String segundoNombre, String primerApellido, String segundoApellido, TipoDocumento tipoDocumento, String numeroDocumento, String correo, String passwordPlana) {
        super(primerNombre, segundoNombre, primerApellido, segundoApellido, tipoDocumento, numeroDocumento, correo, passwordPlana);
    }
    
    // Reconstrucción desde MySQL
    public AgenteVentas(int id, String primerNombre, String segundoNombre, String primerApellido, String segundoApellido,
            TipoDocumento tipoDocumento, String numeroDocumento, String correo, String passwordHash,
            int intentosLogin, boolean cuentaBloqueada) {
        super(id, primerNombre, segundoNombre, primerApellido, segundoApellido, tipoDocumento, numeroDocumento,
                correo, passwordHash, intentosLogin, cuentaBloqueada);
    }
    
    public String getCodigoAgenteVentas() {
        return "AG-" + getId();
    }
    
    @Override
    public Rol obtenerRol() {
        return Rol.AGENTE_VENTAS;
    }
}
