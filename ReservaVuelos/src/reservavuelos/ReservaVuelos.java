package reservavuelos;

import controlador.*;

import repositorio.Repositorio;
import repositorio.RepositorioMemoria;
import repositorio.DatosPrueba;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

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

        Repositorio<Usuario> usuarios = new RepositorioMemoria<>();
        Repositorio<Vuelo> vuelos = new RepositorioMemoria<>();
        Repositorio<Reserva> reservas = new RepositorioMemoria<>();
        Repositorio<Pago> pagos = new RepositorioMemoria<>();

        DatosPrueba.cargarUsuarios(usuarios);
        DatosPrueba.cargarVuelos(vuelos);

        LoginController login = new LoginController(usuarios);
        VueloController vueloCtrl = new VueloController(vuelos);
        ReservaController reservaCtrl = new ReservaController(reservas, pagos);

        SwingUtilities.invokeLater(() -> new VentanaPrincipal(login, reservaCtrl, vueloCtrl).setVisible(true));

    }

}
