package vista;

import javax.swing.table.DefaultTableModel;
import modelo.Vuelo;
import utilidades.Validador;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import modelo.Pasajero;
import modelo.Reserva;
import modelo.Usuario;

public class PanelVuelos extends javax.swing.JPanel implements Actualizable {

    private final VentanaPrincipal ventana;

    public PanelVuelos(VentanaPrincipal ventana) {
        this.ventana = Validador.validarObjetoObligatorio(ventana, "Ventana");
        initComponents();
        cmbOrden.addActionListener(e -> actualizar());
        btnMisReservas.addActionListener(e -> ventana.mostrarPanel(VentanaPrincipal.PANEL_MIS_RESERVAS));
    }

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    public void actualizar() {
        DefaultTableModel modelo = (DefaultTableModel) tblVuelos.getModel();
        modelo.setRowCount(0);

        List<Vuelo> lista = new ArrayList<>(
                ventana.getVuelo().listarVuelos(ventana.getUsuarioActual()));

        switch (cmbOrden.getSelectedIndex()) {
            case 0:
                lista.sort(Comparator.comparing(Vuelo::getCodigoVuelo));
                break;
            case 1:
                lista.sort(Comparator.comparing(Vuelo::getFechaHoraSalida));
                break;
            case 2:
                lista.sort(Comparator.comparing(Vuelo::getFechaHoraSalida).reversed());
                break;
            case 3:
                lista.sort(Comparator.comparingDouble(Vuelo::getPrecioBase));
                break;
            default:
                lista.sort(Comparator.comparingDouble(Vuelo::getPrecioBase).reversed());
        }

        Iterator<Vuelo> it = lista.iterator();
        while (it.hasNext()) {
            Vuelo v = it.next();
            modelo.addRow(new Object[]{
                v.getCodigoVuelo(),
                v.getOrigen(),
                v.getDestino(),
                v.getFechaHoraSalida().format(FORMATO_FECHA),
                String.format("S/ %.2f", v.getPrecioBase())
            });
        }

        lblMensaje.setText("");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblVuelos = new javax.swing.JTable();
        btnReservar = new javax.swing.JButton();
        btnCerrarSesion = new javax.swing.JButton();
        lblMensaje = new javax.swing.JLabel();
        cmbOrden = new javax.swing.JComboBox<>();
        btnMisReservas = new javax.swing.JButton();

        setBackground(new java.awt.Color(45, 45, 48));
        setMaximumSize(new java.awt.Dimension(900, 700));
        setMinimumSize(new java.awt.Dimension(900, 700));
        setPreferredSize(new java.awt.Dimension(900, 700));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(235, 235, 235));
        lblTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTitulo.setText("VUELOS DISPONIBLES");

        tblVuelos.setBackground(new java.awt.Color(55, 55, 60));
        tblVuelos.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tblVuelos.setForeground(new java.awt.Color(235, 235, 235));
        tblVuelos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Codigo", "Origen", "Destino", "Salida", "Precio"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblVuelos.setFillsViewportHeight(true);
        tblVuelos.setGridColor(new java.awt.Color(75, 75, 80));
        tblVuelos.setRowHeight(32);
        tblVuelos.setSelectionBackground(new java.awt.Color(95, 100, 110));
        tblVuelos.setSelectionForeground(new java.awt.Color(255, 255, 255));
        tblVuelos.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblVuelos.getTableHeader().setResizingAllowed(false);
        tblVuelos.getTableHeader().setReorderingAllowed(false);
        jScrollPane1.setViewportView(tblVuelos);

        btnReservar.setBackground(new java.awt.Color(215, 215, 220));
        btnReservar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnReservar.setForeground(new java.awt.Color(30, 30, 35));
        btnReservar.setText("Reservar este vuelo");
        btnReservar.addActionListener(this::btnReservarActionPerformed);

        btnCerrarSesion.setBackground(new java.awt.Color(215, 215, 220));
        btnCerrarSesion.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnCerrarSesion.setForeground(new java.awt.Color(30, 30, 35));
        btnCerrarSesion.setText("Cerrar Sesion");
        btnCerrarSesion.addActionListener(this::btnCerrarSesionActionPerformed);

        lblMensaje.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        lblMensaje.setForeground(new java.awt.Color(230, 90, 90));
        lblMensaje.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        cmbOrden.setBackground(new java.awt.Color(215, 215, 220));
        cmbOrden.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbOrden.setForeground(new java.awt.Color(30, 30, 35));
        cmbOrden.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Por defecto", "Fecha: Mas proxima primero", "Fecha: Mas lejana primero", "Precio: menor a mayor", "Precio: mayor a menor" }));

        btnMisReservas.setBackground(new java.awt.Color(215, 215, 220));
        btnMisReservas.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnMisReservas.setForeground(new java.awt.Color(30, 30, 35));
        btnMisReservas.setText("Mis Reservas");
        btnMisReservas.addActionListener(this::btnMisReservasActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(lblMensaje, javax.swing.GroupLayout.PREFERRED_SIZE, 380, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(232, 232, 232))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(cmbOrden, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(338, 338, 338))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 445, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnMisReservas, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(46, 46, 46))))
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(82, 82, 82)
                        .addComponent(btnReservar, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnCerrarSesion, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(41, 41, 41)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 814, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(45, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(35, 35, 35))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(50, 50, 50)
                        .addComponent(btnMisReservas, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 70, Short.MAX_VALUE)))
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 272, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(40, 40, 40)
                .addComponent(cmbOrden, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnReservar, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCerrarSesion, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addComponent(lblMensaje, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnReservarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReservarActionPerformed
        int fila = tblVuelos.getSelectedRow();
        if (fila == -1) {
            lblMensaje.setText("Selecciona un vuelo");
            return;
        }
        String codigo = (String) tblVuelos.getValueAt(fila, 0);

        Vuelo vuelo = ventana.getVuelo().buscarPorCodigo(codigo);
        if (vuelo == null) {
            lblMensaje.setText("El vuelo ya no existe");
            return;
        }

        if (!(ventana.getUsuarioActual() instanceof Pasajero)) {
            lblMensaje.setText("Solo los pasajeros pueden reservar");
            return;
        }
        Pasajero pasajero = (Pasajero) ventana.getUsuarioActual();

        try {
            Reserva reserva = ventana.getReserva().crearReserva(pasajero, pasajero, vuelo);
            ventana.setReservaActual(reserva);
            ventana.mostrarPanel(VentanaPrincipal.PANEL_ASIENTOS);
        } catch (RuntimeException ex) {
            lblMensaje.setText(ex.getMessage());
        }
    }//GEN-LAST:event_btnReservarActionPerformed

    private void btnCerrarSesionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarSesionActionPerformed
        ventana.setUsuarioActual(null);
        ventana.mostrarPanel(VentanaPrincipal.PANEL_LOGIN);
    }//GEN-LAST:event_btnCerrarSesionActionPerformed

    private void btnMisReservasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMisReservasActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnMisReservasActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCerrarSesion;
    private javax.swing.JButton btnMisReservas;
    private javax.swing.JButton btnReservar;
    private javax.swing.JComboBox<String> cmbOrden;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblMensaje;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JTable tblVuelos;
    // End of variables declaration//GEN-END:variables
}
