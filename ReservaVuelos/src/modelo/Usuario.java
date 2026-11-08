package modelo;

import seguridad.SeguridadPassword;
import utilidades.Validador;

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

        this.primerNombre = Validador.validarAtributoObligatorio(primerNombre, "Primer Nombre");
        this.segundoNombre = Validador.validarAtributoOpcional(segundoNombre);
        this.primerApellido = Validador.validarAtributoObligatorio(primerApellido, "Apellido");
        this.segundoApellido = Validador.validarAtributoOpcional(segundoApellido);
        this.tipoDocumento = Validador.validarAtributosEnum(tipoDocumento,"Tipo Documento");
        this.numeroDocumento = Validador.validarAtributoObligatorio(numeroDocumento, "Numero de Documento");
        this.correo = Validador.exigirCorreoValido(correo);

        this.passwordHash = Validador.validarAtributoObligatorio(seguridadPassword.prepararParaGuardar(passwordPlana), "Contraseña");

        this.id = ++contadorId;
    }

    public int getId() {
        return id;
    }

}
