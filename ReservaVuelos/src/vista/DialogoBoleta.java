package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Frame;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import utilidades.Validador;

public class DialogoBoleta extends JDialog {

    public DialogoBoleta(Frame padre, String textoBoleta) {
        super(padre, "Boleta de Pago", true);
        Validador.validarAtributoObligatorio(textoBoleta, "Boleta");

        JPanel contenedor = new JPanel(new BorderLayout(10, 12));
        contenedor.setBackground(new Color(45, 45, 48));
        contenedor.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JTextArea area = new JTextArea(textoBoleta);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setBackground(new Color(55, 55, 60));
        area.setForeground(new Color(235, 235, 235));
        area.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 88)));

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCerrar.setBackground(new Color(215, 215, 220));
        btnCerrar.setForeground(new Color(30, 30, 35));
        btnCerrar.addActionListener(e -> dispose());

        contenedor.add(scroll, BorderLayout.CENTER);
        contenedor.add(btnCerrar, BorderLayout.SOUTH);

        setContentPane(contenedor);
        setSize(440, 480);
        setResizable(false);
        setLocationRelativeTo(padre);
    }
}
