package reservavuelos;

import controlador.*;

import repositorio.Repositorio;
import repositorio.RepositorioMemoria;
import repositorio.DatosPrueba;

import repositorio.RepositorioUsuarioMySQL;
import repositorio.RepositorioVueloMySQL;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.JOptionPane;

import modelo.Usuario;
import modelo.Vuelo;
import modelo.Pago;
import modelo.Reserva;

import vista.VentanaPrincipal;

public class ReservaVuelos {

    public static void main(String[] args) {

        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
        }

        Repositorio<Usuario> usuarios;
        Repositorio<Vuelo> vuelos;

        try {
            usuarios = new RepositorioUsuarioMySQL();
            vuelos = new RepositorioVueloMySQL();
        } catch (RuntimeException | ExceptionInInitializerError e) {
            JOptionPane.showMessageDialog(null,
                    "No se pudo conectar a la base de datos.\nVerifica que MySQL esté encendido y que db.properties exista.",
                    "Error de conexión", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            System.exit(1);
            return;
        }

        Repositorio<Reserva> reservas = new RepositorioMemoria<>();
        Repositorio<Pago> pagos = new RepositorioMemoria<>();

        if (usuarios.listar().isEmpty()) {
            DatosPrueba.cargarUsuarios(usuarios);
        }
        if (vuelos.listar().isEmpty()) {
            DatosPrueba.cargarVuelos(vuelos);
        }
        LoginController login = new LoginController(usuarios);
        VueloController vueloCtrl = new VueloController(vuelos);
        ReservaController reservaCtrl = new ReservaController(reservas, pagos);

        SwingUtilities.invokeLater(() -> new VentanaPrincipal(login, reservaCtrl, vueloCtrl).setVisible(true));

    }

}
