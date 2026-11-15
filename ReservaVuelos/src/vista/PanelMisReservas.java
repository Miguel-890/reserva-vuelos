package vista;

import java.util.Iterator;
import javax.swing.table.DefaultTableModel;
import modelo.Boleta;
import modelo.EstadoReserva;
import modelo.Pago;
import modelo.Reserva;
import utilidades.Validador;

public class PanelMisReservas extends javax.swing.JPanel implements Actualizable {

    private final VentanaPrincipal ventana;

    public PanelMisReservas(VentanaPrincipal ventana) {
        this.ventana = Validador.validarObjetoObligatorio(ventana, "Ventana");
        initComponents();
        btnCancelar.addActionListener(e -> cancelarReserva());
        btnVolver.addActionListener(e -> ventana.mostrarPanel(VentanaPrincipal.PANEL_VUELOS));
        btnCerrarSesion.addActionListener(e -> cerrarSesion());
        btnContinuar.addActionListener(e -> continuar());
        btnVerBoleta.addActionListener(e -> verBoleta());
    }

    @Override
    public void actualizar() {
        DefaultTableModel modelo = (DefaultTableModel) tblReservas.getModel();
        modelo.setRowCount(0);
        lblMensaje.setText("");

        try {
            Iterator<Reserva> it = ventana.getReserva()
                    .listarReservas(ventana.getUsuarioActual())
                    .iterator();

            while (it.hasNext()) {
                Reserva r = it.next();
                modelo.addRow(new Object[]{
                    r.getCodigoReserva(),
                    r.getVuelo().getCodigoVuelo(),
                    r.getEstado().toString(),
                    String.format("S/ %.2f", r.calcularTotal())
                });
            }
        } catch (SecurityException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    private Reserva obtenerReservaSeleccionada() {
        int fila = tblReservas.getSelectedRow();
        if (fila == -1) {
            lblMensaje.setText("Selecciona una reserva");
            return null;
        }

        String codigo = tblReservas.getValueAt(fila, 0).toString();

        try {
            Iterator<Reserva> it = ventana.getReserva()
                    .listarReservas(ventana.getUsuarioActual())
                    .iterator();

            while (it.hasNext()) {
                Reserva actual = it.next();
                if (actual.getCodigoReserva().equalsIgnoreCase(codigo)) {
                    return actual;
                }
            }
        } catch (SecurityException e) {
            lblMensaje.setText(e.getMessage());
        }

        return null;
    }

    private void cancelarReserva() {
        Reserva r = obtenerReservaSeleccionada();
        if (r == null) {
            return;
        }

        try {
            if (ventana.getReserva().cancelarReserva(ventana.getUsuarioActual(), r.getCodigoReserva())) {
                actualizar();
                lblMensaje.setText("Reserva Cancelada");
            } else {
                lblMensaje.setText("No se pudo Cancelar");
            }
        } catch (SecurityException ex) {
            lblMensaje.setText(ex.getMessage());
        }
    }

    private void cerrarSesion() {
        ventana.setUsuarioActual(null);
        ventana.setReservaActual(null);
        ventana.mostrarPanel(VentanaPrincipal.PANEL_LOGIN);
    }

    private void continuar() {
        Reserva r = obtenerReservaSeleccionada();
        if (r == null) {
            return;
        }

        EstadoReserva e = r.getEstado();
        if (e != EstadoReserva.PENDIENTE && e != EstadoReserva.CONFIRMADA) {
            lblMensaje.setText("Solo puedes continuar compras pendientes o confirmadas ");
            return;
        }

        ventana.setReservaActual(r);
        ventana.mostrarPanel(VentanaPrincipal.PANEL_ASIENTOS);
    }

    private void verBoleta() {
        Reserva r = obtenerReservaSeleccionada();
        if (r == null) {
            return;
        }

        if (r.getEstado() != EstadoReserva.PAGADA) {
            lblMensaje.setText("Solo las reservas pagadas tienen boleta");
            return;
        }

        try {
            Pago pago = ventana.getReserva().buscarPagoDeReserva(ventana.getUsuarioActual(),
                    r.getCodigoReserva());

            if (pago == null) {
                lblMensaje.setText("Esta reserva no tiene pago registrado");
                return;
            }

            Boleta boleta = ventana.getReserva().emitirBoleta(ventana.getUsuarioActual(),
                    pago.getCodigoPago());
            new DialogoBoleta(ventana, boleta.generarComprobante()).setVisible(true);
        } catch (SecurityException | java.util.NoSuchElementException ex) {
            lblMensaje.setText(ex.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblReservas = new javax.swing.JTable();
        btnContinuar = new javax.swing.JButton();
        btnVolver = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();
        btnCerrarSesion = new javax.swing.JButton();
        btnVerBoleta = new javax.swing.JButton();
        lblMensaje = new javax.swing.JLabel();

        setBackground(new java.awt.Color(45, 45, 48));
        setMaximumSize(new java.awt.Dimension(900, 700));
        setMinimumSize(new java.awt.Dimension(900, 700));
        setPreferredSize(new java.awt.Dimension(900, 700));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(235, 235, 235));
        lblTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitulo.setText("MIS RESERVAS");

        tblReservas.setBackground(new java.awt.Color(55, 55, 60));
        tblReservas.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tblReservas.setForeground(new java.awt.Color(235, 235, 235));
        tblReservas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Codigo", "Vuelo", "Estado", "Total"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblReservas.setFillsViewportHeight(true);
        tblReservas.setGridColor(new java.awt.Color(75, 75, 80));
        tblReservas.setRowHeight(32);
        tblReservas.setSelectionBackground(new java.awt.Color(95, 100, 110));
        tblReservas.setSelectionForeground(new java.awt.Color(255, 255, 255));
        jScrollPane2.setViewportView(tblReservas);
        if (tblReservas.getColumnModel().getColumnCount() > 0) {
            tblReservas.getColumnModel().getColumn(0).setResizable(false);
            tblReservas.getColumnModel().getColumn(1).setResizable(false);
            tblReservas.getColumnModel().getColumn(2).setResizable(false);
            tblReservas.getColumnModel().getColumn(3).setResizable(false);
        }

        btnContinuar.setBackground(new java.awt.Color(215, 215, 220));
        btnContinuar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnContinuar.setForeground(new java.awt.Color(30, 30, 35));
        btnContinuar.setText("Continuar");
        btnContinuar.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);

        btnVolver.setBackground(new java.awt.Color(215, 215, 220));
        btnVolver.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnVolver.setForeground(new java.awt.Color(30, 30, 35));
        btnVolver.setText("<- Volver a Vuelos");
        btnVolver.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);

        btnCancelar.setBackground(new java.awt.Color(215, 215, 220));
        btnCancelar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnCancelar.setForeground(new java.awt.Color(30, 30, 35));
        btnCancelar.setText("Cancelar ");
        btnCancelar.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);

        btnCerrarSesion.setBackground(new java.awt.Color(215, 215, 220));
        btnCerrarSesion.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnCerrarSesion.setForeground(new java.awt.Color(30, 30, 35));
        btnCerrarSesion.setText("Cerrar Sesion");
        btnCerrarSesion.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);

        btnVerBoleta.setBackground(new java.awt.Color(215, 215, 220));
        btnVerBoleta.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnVerBoleta.setForeground(new java.awt.Color(30, 30, 35));
        btnVerBoleta.setText("Ver Boleta");
        btnVerBoleta.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);

        lblMensaje.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        lblMensaje.setForeground(new java.awt.Color(230, 90, 90));
        lblMensaje.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(57, 57, 57)
                .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(72, 72, 72)
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 251, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnCerrarSesion, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(55, 55, 55))
            .addGroup(layout.createSequentialGroup()
                .addGap(113, 113, 113)
                .addComponent(btnContinuar, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnVerBoleta, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(122, 122, 122))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblMensaje, javax.swing.GroupLayout.PREFERRED_SIZE, 430, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(228, 228, 228))
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 861, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(351, 351, 351)
                        .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(21, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(41, 41, 41)
                        .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(64, 64, 64))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnCerrarSesion, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(40, 40, 40)))
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 296, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addComponent(lblMensaje, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnContinuar, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnVerBoleta, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 30, Short.MAX_VALUE)
                .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnCerrarSesion;
    private javax.swing.JButton btnContinuar;
    private javax.swing.JButton btnVerBoleta;
    private javax.swing.JButton btnVolver;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblMensaje;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JTable tblReservas;
    // End of variables declaration//GEN-END:variables
}
