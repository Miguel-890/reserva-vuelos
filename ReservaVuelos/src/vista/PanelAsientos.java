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
import modelo.EstadoReserva;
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
            lblEstado.setText("Estado: -");
            
            btnSeleccionar.setEnabled(false);
            btnConfirmar.setEnabled(false);
            btnPagar.setEnabled(false);
            return;
        }

        Vuelo vuelo = reserva.getVuelo();
        lblCodigoVuelo.setText("Vuelo: " + vuelo.getCodigoVuelo());
        lblEstado.setText("Estado: " + reserva.getEstado());

        Iterator<Asiento> it = vuelo.iterator();
        while (it.hasNext()) {
            Asiento asiento = it.next();
            modelo.addRow(new Object[]{
                asiento.getNumeroAsiento(),
                asiento.isDisponible() ? "Libre" : "Ocupado"
            });
        }

        lblTotal.setText(String.format("Total: S/ %.2f", reserva.calcularTotal()));
        EstadoReserva estado = reserva.getEstado();
        btnSeleccionar.setEnabled(estado == EstadoReserva.PENDIENTE);
        btnConfirmar.setEnabled(estado == EstadoReserva.PENDIENTE);
        btnPagar.setEnabled(estado == EstadoReserva.CONFIRMADA);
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
                actualizar();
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
        btnConfirmar = new javax.swing.JButton();
        lblMetodoPago = new javax.swing.JLabel();
        btnSeleccionar = new javax.swing.JButton();
        cmbMetodoPago = new javax.swing.JComboBox<>();
        lblTotal = new javax.swing.JLabel();
        btnPagar = new javax.swing.JButton();
        lblMensaje = new javax.swing.JLabel();
        btnVolver = new javax.swing.JButton();
        btnCerrarSesion = new javax.swing.JButton();
        lblEstado = new javax.swing.JLabel();

        jButton1.setText("jButton1");

        setBackground(new java.awt.Color(45, 45, 48));
        setMaximumSize(new java.awt.Dimension(900, 650));
        setMinimumSize(new java.awt.Dimension(900, 700));
        setName(""); // NOI18N
        setPreferredSize(new java.awt.Dimension(900, 700));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(235, 235, 235));
        lblTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitulo.setText("Selección de Asientos");
        lblTitulo.setToolTipText("");

        lblCodigoVuelo.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblCodigoVuelo.setForeground(new java.awt.Color(235, 235, 235));
        lblCodigoVuelo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblCodigoVuelo.setText("Vuelo: -");

        jScrollPane1.setBackground(new java.awt.Color(55, 55, 60));
        jScrollPane1.setForeground(new java.awt.Color(235, 235, 235));

        tblAsientos.setBackground(new java.awt.Color(55, 55, 60));
        tblAsientos.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tblAsientos.setForeground(new java.awt.Color(235, 235, 235));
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
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblAsientos.setToolTipText("Tabla de asientos disponibles");
        tblAsientos.setFillsViewportHeight(true);
        tblAsientos.setGridColor(new java.awt.Color(75, 75, 80));
        tblAsientos.setRowHeight(32);
        tblAsientos.setSelectionBackground(new java.awt.Color(95, 100, 110));
        tblAsientos.setSelectionForeground(new java.awt.Color(255, 255, 255));
        jScrollPane1.setViewportView(tblAsientos);
        if (tblAsientos.getColumnModel().getColumnCount() > 0) {
            tblAsientos.getColumnModel().getColumn(0).setResizable(false);
            tblAsientos.getColumnModel().getColumn(1).setResizable(false);
            tblAsientos.getColumnModel().getColumn(2).setResizable(false);
            tblAsientos.getColumnModel().getColumn(3).setResizable(false);
        }

        btnConfirmar.setBackground(new java.awt.Color(215, 215, 220));
        btnConfirmar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnConfirmar.setForeground(new java.awt.Color(30, 30, 35));
        btnConfirmar.setText("Confirmar Reserva");
        btnConfirmar.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);

        lblMetodoPago.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblMetodoPago.setForeground(new java.awt.Color(235, 235, 235));
        lblMetodoPago.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblMetodoPago.setText("Método de pago:");

        btnSeleccionar.setBackground(new java.awt.Color(215, 215, 220));
        btnSeleccionar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnSeleccionar.setForeground(new java.awt.Color(30, 30, 35));
        btnSeleccionar.setText("Seleccionar asiento");
        btnSeleccionar.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);

        cmbMetodoPago.setBackground(new java.awt.Color(215, 215, 220));
        cmbMetodoPago.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbMetodoPago.setForeground(new java.awt.Color(30, 30, 35));
        cmbMetodoPago.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Efectivo", "Tarjeta de crédito", "Tarjeta de débito", "Transferencia", "Yape/Plin" }));

        lblTotal.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTotal.setForeground(new java.awt.Color(235, 235, 235));
        lblTotal.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTotal.setText("Total: S/ 0.00");
        lblTotal.setToolTipText("");

        btnPagar.setBackground(new java.awt.Color(215, 215, 220));
        btnPagar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnPagar.setForeground(new java.awt.Color(30, 30, 35));
        btnPagar.setText("Pagar");
        btnPagar.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);

        lblMensaje.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        lblMensaje.setForeground(new java.awt.Color(230, 90, 90));
        lblMensaje.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblMensaje.setText("    ");
        lblMensaje.setToolTipText("");

        btnVolver.setBackground(new java.awt.Color(215, 215, 220));
        btnVolver.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnVolver.setForeground(new java.awt.Color(30, 30, 35));
        btnVolver.setText(" <- Volver");
        btnVolver.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);

        btnCerrarSesion.setBackground(new java.awt.Color(215, 215, 220));
        btnCerrarSesion.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnCerrarSesion.setForeground(new java.awt.Color(30, 30, 35));
        btnCerrarSesion.setText("Cerrar sesion");
        btnCerrarSesion.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);

        lblEstado.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblEstado.setForeground(new java.awt.Color(235, 235, 235));
        lblEstado.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblEstado.setText("Estado: -");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(166, 166, 166)
                .addComponent(lblCodigoVuelo, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(166, 166, 166))
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(137, 137, 137)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(btnSeleccionar, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(btnConfirmar, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblMetodoPago)
                                .addGap(18, 18, 18)
                                .addComponent(cmbMetodoPago, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(141, 141, 141)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnPagar, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(12, 12, 12)
                                .addComponent(lblTotal))))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(26, 26, 26)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 846, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(28, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(60, 60, 60)
                .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnCerrarSesion, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(59, 59, 59))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(289, 289, 289))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(lblMensaje, javax.swing.GroupLayout.PREFERRED_SIZE, 360, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(239, 239, 239))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(28, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCerrarSesion, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(5, 5, 5)
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCodigoVuelo, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblEstado))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 281, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 27, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(btnSeleccionar, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnConfirmar, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(lblTotal)
                        .addGap(55, 55, 55)))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbMetodoPago, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblMetodoPago)
                    .addComponent(btnPagar, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblMensaje, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCerrarSesion;
    private javax.swing.JButton btnConfirmar;
    private javax.swing.JButton btnPagar;
    private javax.swing.JButton btnSeleccionar;
    private javax.swing.JButton btnVolver;
    private javax.swing.JComboBox<String> cmbMetodoPago;
    private javax.swing.JButton jButton1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCodigoVuelo;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblMensaje;
    private javax.swing.JLabel lblMetodoPago;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JTable tblAsientos;
    // End of variables declaration//GEN-END:variables
}
