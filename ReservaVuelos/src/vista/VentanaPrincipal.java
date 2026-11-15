package vista;

import controlador.LoginController;
import controlador.ReservaController;
import controlador.VueloController;
import java.awt.CardLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import modelo.Usuario;
import utilidades.Validador;

public class VentanaPrincipal extends JFrame {

    public static final String PANEL_LOGIN = "LOGIN";
    public static final String PANEL_VUELOS = "VUELOS";
    public static final String PANEL_ASIENTOS = "ASIENTOS";
    public static final String PANEL_MIS_RESERVAS = "MIS_RESERVAS";
    public static final String PANEL_GESTION_VUELOS = "GESTION_VUELOS";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contenedor = new JPanel(cardLayout);

    private final LoginController login;
    private final ReservaController reserva;
    private final VueloController vuelo;
    private final PanelVuelos panelVuelos;

    private Usuario usuarioActual;

    public VentanaPrincipal(LoginController login, ReservaController reserva, VueloController vuelo) {
        super("Reserva de Vuelos");

        this.login = Validador.validarObjetoObligatorio(login, "Login");
        this.reserva = Validador.validarObjetoObligatorio(reserva, "Reserva");
        this.vuelo = Validador.validarObjetoObligatorio(vuelo, "Vuelo");

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        contenedor.add(new PanelLogin(this), PANEL_LOGIN);

        panelVuelos = new PanelVuelos(this);
        contenedor.add(panelVuelos, PANEL_VUELOS);

        contenedor.add(crearPanelProvisional("Pantalla: Selección de Asientos",
                "Ir a Mis Reservas", PANEL_MIS_RESERVAS), PANEL_ASIENTOS);

        contenedor.add(crearPanelProvisional("Pantalla: Mis Reservas",
                "Ir a Gestión de Vuelos", PANEL_GESTION_VUELOS), PANEL_MIS_RESERVAS);

        contenedor.add(crearPanelProvisional("Pantalla: Gestión de Vuelos",
                "Volver al Login", PANEL_LOGIN), PANEL_GESTION_VUELOS);

        add(contenedor);
        mostrarPanel(PANEL_LOGIN);
    }

    private JPanel crearPanelProvisional(String textoEtiqueta, String textoBoton, String panelDestino) {
        JPanel panel = new JPanel();
        panel.add(new JLabel(textoEtiqueta));

        JButton boton = new JButton(textoBoton);
        boton.addActionListener(e -> mostrarPanel(panelDestino));
        panel.add(boton);

        return panel;
    }

    public void mostrarPanel(String nombre) {
        if (nombre.equals(PANEL_VUELOS)) {
            panelVuelos.actualizar();
        }
        cardLayout.show(contenedor, nombre);
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public void setUsuarioActual(Usuario usuario) {
        this.usuarioActual = usuario;      // puede ser null (cerrar sesión)
    }

    public LoginController getLogin() {
        return login;
    }

    public ReservaController getReserva() {
        return reserva;
    }

    public VueloController getVuelo() {
        return vuelo;
    }

}
