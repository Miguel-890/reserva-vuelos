
package vista;
import controlador.ReservaController;
import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import modelo.Asiento;
import modelo.Boleta;
import modelo.MetodoPago;
import modelo.Pago;
import modelo.Reserva;
import modelo.Usuario;
import modelo.Vuelo;
import utilidades.Validador;

public class PanelAsientos extends javax.swing.JPanel implements Actualizable {

    private final VentanaPrincipal ventana;

    public PanelAsientos(VentanaPrincipal ventana) {
        this.ventana = Validador.validarObjetoObligatorio(ventana, "Ventana");
        initComponents();
        configurarTabla();
        llenarMetodosPago();
        configurarEventos();
    }
      private void configurarTabla() {
        DefaultTableModel modelo = new DefaultTableModel(new Object[]{"Asiento", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tblAsientos.setModel(modelo);
        tblAsientos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private void llenarMetodosPago() {
        DefaultComboBoxModel<String> modelo = new DefaultComboBoxModel<>();
        Iterator<MetodoPago> it = Arrays.asList(MetodoPago.values()).iterator();
        while (it.hasNext()) {
            modelo.addElement(it.next().name().replace('_', ' '));
        }
        cmbMetodoPago.setModel(modelo);
    }

    private void configurarEventos() {
        btnSeleccionar.addActionListener(e -> seleccionarAsiento());
        btnConfirmar.addActionListener(e -> confirmarReserva());
        btnPagar.addActionListener(e -> pagarReserva());
        btnActualizar.addActionListener(e -> actualizar());
        btnVolver.addActionListener(e -> ventana.mostrarPanel(VentanaPrincipal.PANEL_VUELOS));
        btnCerrarSesion.addActionListener(e -> cerrarSesion());
    }

    // ---------- Actualizable ----------

    @Override
    public void actualizar() {
        DefaultTableModel modelo = (DefaultTableModel) tblAsientos.getModel();
        modelo.setRowCount(0);
        lblMensaje.setText("");

        Reserva reserva = ventana.getReservaActual();
        if (reserva == null) {
            lblCodigoVuelo.setText("Vuelo: -");
            lblTotal.setText("Total: S/ 0.00");
            lblMensaje.setText("No hay una reserva activa");
            return;
        }

        Vuelo vuelo = reserva.getVuelo();
        lblCodigoVuelo.setText("Vuelo: " + vuelo.getCodigoVuelo());

        Iterator<Asiento> it = vuelo.iterator();
        while (it.hasNext()) {
            Asiento asiento = it.next();
            modelo.addRow(new Object[]{
                asiento.getNumeroAsiento(),
                asiento.isDisponible() ? "Libre" : "Ocupado"
            });
        }

        lblTotal.setText(String.format("Total: S/ %.2f", reserva.calcularTotal()));
    }

    // ---------- Acciones ----------

    private Reserva obtenerReservaActual() {
        Reserva reserva = ventana.getReservaActual();
        if (reserva == null) {
            lblMensaje.setText("No hay una reserva activa");
        }
        return reserva;
    }

    private void seleccionarAsiento() {
        Reserva reserva = obtenerReservaActual();
        if (reserva == null) {
            return;
        }
        int fila = tblAsientos.getSelectedRow();
        if (fila == -1) {
            lblMensaje.setText("Selecciona un asiento");
            return;
        }
        String numero = (String) tblAsientos.getValueAt(fila, 0);

        try {
            boolean ok = ventana.getReserva().seleccionarAsiento(
                    ventana.getUsuarioActual(), reserva.getCodigoReserva(), numero);
            if (ok) {
                actualizar();
                lblMensaje.setText("Asiento " + numero + " seleccionado");
            } else {
                lblMensaje.setText("No se pudo seleccionar el asiento");
            }
        } catch (IllegalStateException | IllegalArgumentException | SecurityException ex) {
            lblMensaje.setText(ex.getMessage());
        }
    }

    private void confirmarReserva() {
        Reserva reserva = obtenerReservaActual();
        if (reserva == null) {
            return;
        }
        try {
            boolean ok = ventana.getReserva().confirmarReserva(
                    ventana.getUsuarioActual(), reserva.getCodigoReserva());
            if (ok) {
                lblMensaje.setText("Reserva confirmada. Ya puedes pagar");
            } else {
                lblMensaje.setText("No se pudo confirmar la reserva");
            }
        } catch (SecurityException ex) {
            lblMensaje.setText(ex.getMessage());
        }
    }

    private void pagarReserva() {
        Reserva reserva = obtenerReservaActual();
        if (reserva == null) {
            return;
        }
        MetodoPago metodo = MetodoPago.values()[cmbMetodoPago.getSelectedIndex()];
        ReservaController controlador = ventana.getReserva();
        Usuario usuario = ventana.getUsuarioActual();

        try {
            Pago pago = controlador.pagarReserva(
                    usuario, reserva.getCodigoReserva(), reserva.calcularTotal(), metodo);
            Boleta boleta = controlador.emitirBoleta(usuario, pago.getCodigoPago());

            // Provisional: cuando exista DialogoBoleta (Persona 3) se cambia por
            // new DialogoBoleta((javax.swing.JFrame) ventana, boleta).setVisible(true);
            JOptionPane.showMessageDialog(this, boleta.generarComprobante(),
                    "Boleta", JOptionPane.INFORMATION_MESSAGE);

            ventana.setReservaActual(null);
            ventana.mostrarPanel(VentanaPrincipal.PANEL_VUELOS);
        } catch (IllegalStateException | IllegalArgumentException
                | SecurityException | NoSuchElementException ex) {
            lblMensaje.setText(ex.getMessage());
        }
    }

    private void cerrarSesion() {
        ventana.setUsuarioActual(null);
        ventana.setReservaActual(null);
        ventana.mostrarPanel(VentanaPrincipal.PANEL_LOGIN);
    }
    
  
   

   
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jButton1 = new javax.swing.JButton();
        lblTitulo = new javax.swing.JLabel();
        lblCodigoVuelo = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblAsientos = new javax.swing.JTable();
        lblNumeroAsientos = new javax.swing.JLabel();
        btnConfirmar = new javax.swing.JButton();
        lblMetodoPago = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        btnActualizar = new javax.swing.JButton();
        btnSeleccionar = new javax.swing.JButton();
        cmbMetodoPago = new javax.swing.JComboBox<>();
        lblTotal = new javax.swing.JLabel();
        btnPagar = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();
        lblMensaje = new javax.swing.JLabel();
        btnCerrarSesion = new javax.swing.JButton();

        jButton1.setText("jButton1");

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(0, 255, 255));
        lblTitulo.setText("Selección de Asientos");
        lblTitulo.setToolTipText("");

        lblCodigoVuelo.setText("Vuelo: VU-0001");

        tblAsientos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tblAsientos.setToolTipText("Tabla de asientos disponibles");
        jScrollPane1.setViewportView(tblAsientos);

        lblNumeroAsientos.setText("Asientos disponibles");

        btnConfirmar.setText("Confirmar Reserva");

        lblMetodoPago.setText("Método de pago:");

        jLabel1.setText("Lista de asientos");

        btnActualizar.setText("Actualizar");

        btnSeleccionar.setText("Seleccionar asiento");

        cmbMetodoPago.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Efectivo", "Tarjeta de crédito", "Tarjeta de débito", "Transferencia", "Yape/Plin" }));

        lblTotal.setText("Total: S/ 0.00");
        lblTotal.setToolTipText("");

        btnPagar.setText("Pagar");

        btnVolver.setText("Volver");

        lblMensaje.setText("Mensajes de operación");

        btnCerrarSesion.setText("Cerrar sesion");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(117, 117, 117)
                .addComponent(lblNumeroAsientos)
                .addGap(18, 18, 18)
                .addComponent(jLabel1)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 363, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(119, 119, 119))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(lblCodigoVuelo)
                        .addGap(274, 274, 274))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(btnVolver)
                            .addComponent(btnPagar))
                        .addGap(153, 153, 153)
                        .addComponent(btnCerrarSesion)
                        .addGap(25, 25, 25))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblMetodoPago)
                                .addGap(58, 58, 58)
                                .addComponent(cmbMetodoPago, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(btnSeleccionar))
                        .addGap(101, 101, 101)
                        .addComponent(lblTotal)
                        .addGap(79, 79, 79))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(149, 149, 149)
                        .addComponent(btnConfirmar)
                        .addContainerGap())))
            .addGroup(layout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addComponent(lblMensaje)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(0, 64, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 488, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(91, 91, 91))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(btnActualizar)
                        .addGap(274, 274, 274))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblCodigoVuelo)
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNumeroAsientos)
                    .addComponent(jLabel1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 282, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSeleccionar)
                    .addComponent(lblMensaje))
                .addGap(30, 30, 30)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbMetodoPago, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblMetodoPago)
                    .addComponent(lblTotal))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 62, Short.MAX_VALUE)
                .addComponent(btnActualizar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnConfirmar)
                .addGap(12, 12, 12)
                .addComponent(btnPagar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnVolver)
                    .addComponent(btnCerrarSesion))
                .addGap(19, 19, 19))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnCerrarSesion;
    private javax.swing.JButton btnConfirmar;
    private javax.swing.JButton btnPagar;
    private javax.swing.JButton btnSeleccionar;
    private javax.swing.JButton btnVolver;
    private javax.swing.JComboBox<String> cmbMetodoPago;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCodigoVuelo;
    private javax.swing.JLabel lblMensaje;
    private javax.swing.JLabel lblMetodoPago;
    private javax.swing.JLabel lblNumeroAsientos;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JTable tblAsientos;
    // End of variables declaration//GEN-END:variables
}
