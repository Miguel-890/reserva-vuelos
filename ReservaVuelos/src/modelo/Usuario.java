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
        this.primerApellido = Validador.validarAtributoObligatorio(primerApellido, "Primer Apellido");
        this.segundoApellido = Validador.validarAtributoOpcional(segundoApellido);
        this.tipoDocumento = Validador.validarObjetoObligatorio(tipoDocumento, "Tipo Documento");
        this.numeroDocumento = Validador.validarAtributoObligatorio(numeroDocumento, "Numero de Documento");
        this.correo = Validador.exigirCorreoValido(correo);

        Validador.exigirPasswordPresente(passwordPlana);
        this.passwordHash = seguridadPassword.prepararParaGuardar(passwordPlana);

        this.id = ++contadorId;
    }

    // Constructor de reconstrucción desde MySQL (NO re-hashea ni autogenera id)
    protected Usuario(int id, String primerNombre, String segundoNombre, String primerApellido,
            String segundoApellido, TipoDocumento tipoDocumento, String numeroDocumento,
            String correo, String passwordHash, int intentosLogin, boolean cuentaBloqueada) {

        if (id <= 0) {
            throw new IllegalArgumentException("El ID de usuario desde BD debe ser positivo");
        }
        this.id = id;
        sincronizarContadorId(id);

        this.primerNombre = Validador.validarAtributoObligatorio(primerNombre, "Primer Nombre");
        this.segundoNombre = Validador.validarAtributoOpcional(segundoNombre);
        this.primerApellido = Validador.validarAtributoObligatorio(primerApellido, "Primer Apellido");
        this.segundoApellido = Validador.validarAtributoOpcional(segundoApellido);
        this.tipoDocumento = Validador.validarObjetoObligatorio(tipoDocumento, "Tipo Documento");
        this.numeroDocumento = Validador.validarAtributoObligatorio(numeroDocumento, "Numero de Documento");
        this.correo = Validador.exigirCorreoValido(correo);
        this.passwordHash = Validador.validarAtributoObligatorio(passwordHash, "Password Hash");
        this.intentosLogin = Math.max(0, intentosLogin);
        this.cuentaBloqueada = cuentaBloqueada;
    }

    public static void sincronizarContadorId(int idLeido) {
        if (idLeido > contadorId) {
            contadorId = idLeido;
        }
    }

    public int getId() {
        return id;
    }

    public String getPrimerNombre() {
        return primerNombre;
    }

    public String getSegundoNombre() {
        return segundoNombre;
    }

    public String getNombres() {
        String nombresCompleto = this.primerNombre;
        if (!this.segundoNombre.isBlank()) {
            nombresCompleto += " " + this.segundoNombre;
        }
        return nombresCompleto;
    }

    public String getPrimerApellido() {
        return primerApellido;
    }

    public String getApellidos() {
        String apellidoCompleto = this.primerApellido;
        if (!this.segundoApellido.isBlank()) {
            apellidoCompleto += " " + this.segundoApellido;
        }
        return apellidoCompleto;
    }

    public String getNombreCompleto() {
        return getNombres() + " " + getApellidos();
    }

    public String getSegundoApellido() {
        return segundoApellido;
    }

    public TipoDocumento getTipoDocumento() {
        return tipoDocumento;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public String getCorreo() {
        return correo;
    }

    public int getIntentosRestantes() {
        return (Math.max(0, MAX_INTENTOS - this.intentosLogin));
    }

    public int getIntentosLogin() {
        return intentosLogin;
    }

    public boolean isCuentaBloqueada() {
        return cuentaBloqueada;
    }

    public abstract Rol obtenerRol();

    public boolean iniciarSesion(String passwordIntento) {
        if (this.cuentaBloqueada) {
            return false;
        }
        if (seguridadPassword.verificarCoincidencia(passwordIntento, passwordHash)) {
            this.intentosLogin = 0;
            return true;
        }
        this.intentosLogin++;

        if (this.intentosLogin >= MAX_INTENTOS) {
            this.cuentaBloqueada = true;
        }
        return false;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void desbloquear() {
        this.intentosLogin = 0;
        this.cuentaBloqueada = false;
    }

}
