package modelo;

import seguridad.SeguridadPassword;

public abstract class Usuario {

    private int id;
    private String primerNombre;
    private String segundoNombre;
    private String primerApellido;
    private String segundoApellido;

    private TipoDocumento tipoDocumento;
    private String numeroDocumento;
    
    private SeguridadPassword seguridadPassword = new SeguridadPassword();
    protected String correo;
    private String passwordHash;

    private static final int MAX_INTENTOS = 5;
    private int intentosLogin = 0;

    private boolean cuentaBloqueada = false;
    private static int contadorId = 0;

    public Usuario(String primerNombre, String segundoNombre, String primerApellido,
            String segundoApellido, TipoDocumento tipoDocumento, String numeroDocumento,
            String correo, String passwordPlana) {

        this.primerNombre = primerNombre;
        this.segundoNombre = segundoNombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.tipoDocumento = tipoDocumento;
        this.numeroDocumento = numeroDocumento;
        this.correo = correo;

        this.passwordHash = seguridadPassword.prepararParaGuardar(passwordPlana);
        
        this.id = ++contadorId;

    }

    public int getId() {
        return id;
    }
    
    

}
