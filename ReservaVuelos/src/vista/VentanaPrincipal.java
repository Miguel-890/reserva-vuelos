package vista;

import controlador.LoginController;
import controlador.ReservaController;
import controlador.VueloController;
import java.awt.CardLayout;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import modelo.Reserva;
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
    private final Map<String, JPanel> paneles = new HashMap<>();

    private final LoginController login;
    private final ReservaController reserva;
    private final VueloController vuelo;

    private Usuario usuarioActual;
    private Reserva reservaActual;

    public VentanaPrincipal(LoginController login, ReservaController reserva, VueloController vuelo) {
        super("Reserva de Vuelos");

        this.login = Validador.validarObjetoObligatorio(login, "Login");
        this.reserva = Validador.validarObjetoObligatorio(reserva, "Reserva");
        this.vuelo = Validador.validarObjetoObligatorio(vuelo, "Vuelo");

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        registrar(PANEL_LOGIN, new PanelLogin(this));
        registrar(PANEL_VUELOS, new PanelVuelos(this));

        registrar(PANEL_ASIENTOS, crearPanelProvisional("Pantalla: Selección de Asientos",
                "Ir a Mis Reservas", PANEL_MIS_RESERVAS));

        registrar(PANEL_MIS_RESERVAS, crearPanelProvisional("Pantalla: Mis Reservas",
                "Ir a Gestión de Vuelos", PANEL_GESTION_VUELOS));

        registrar(PANEL_GESTION_VUELOS, crearPanelProvisional("Pantalla: Gestión de Vuelos",
                "Volver al Login", PANEL_LOGIN));

        add(contenedor);
        mostrarPanel(PANEL_LOGIN);
    }

    private void registrar(String nombre, JPanel panel) {
        paneles.put(nombre, panel);
        contenedor.add(panel, nombre);
    }

    private JPanel crearPanelProvisional(String textoEtiqueta, String textoBoton, String panelDestino) {
        JPanel panel = new JPanel();
        panel.add(new JLabel(textoEtiqueta));

        JButton boton = new JButton(textoBoton);
        boton.addActionListener(e -> mostrarPanel(panelDestino));
        panel.add(boton);

        return panel;
    }

    public void mostrarPanel(String nombrePanel) {
        JPanel panel = paneles.get(nombrePanel);
        if (panel instanceof Actualizable) {
            ((Actualizable) panel).actualizar();
        }
        cardLayout.show(contenedor, nombrePanel);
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

    public void setUsuarioActual(Usuario usuario) {
        this.usuarioActual = usuario;
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public void setReservaActual(Reserva reserva) {
        this.reservaActual = reserva;
    }

    public Reserva getReservaActual() {
        return reservaActual;
    }
}
