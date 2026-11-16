package vista;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Iterator;
import javax.swing.table.DefaultTableModel;
import modelo.TamanoAvion;
import modelo.Vuelo;
import utilidades.Validador;

public class PanelGestionVuelos extends javax.swing.JPanel implements Actualizable {

    private final VentanaPrincipal ventana;
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public PanelGestionVuelos(VentanaPrincipal ventana) {
        this.ventana = Validador.validarObjetoObligatorio(ventana, "Ventana");
        initComponents();

        cmbTamano.removeAllItems();
        for (TamanoAvion t : TamanoAvion.values()) {
            cmbTamano.addItem(t.toString());
        }

        btnCrear.addActionListener(e -> crearVuelo());
        btnEliminar.addActionListener(e -> eliminarVuelo());
        btnCerrarSesion.addActionListener(e -> cerrarSesion());
    }

    @Override
    public void actualizar() {
        DefaultTableModel modelo = (DefaultTableModel) tblVuelos.getModel();
        modelo.setRowCount(0);
        lblMensaje.setText("");

        try {
            Iterator<Vuelo> it = ventana.getVuelo()
                    .listarVuelos(ventana.getUsuarioActual())
                    .iterator();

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
        } catch (SecurityException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    private void crearVuelo() {
        try {
            String destino = txtDestino.getText();
            String origen = txtOrigen.getText();
            LocalDateTime fechaSalida = LocalDateTime.parse(txtFechaHora.getText().trim(), FORMATO_FECHA);
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            TamanoAvion tamanoAvion = TamanoAvion.values()[cmbTamano.getSelectedIndex()];

            Vuelo v = new Vuelo(origen, destino, fechaSalida, tamanoAvion, precio);
            ventana.getVuelo().crearVuelo(v, ventana.getUsuarioActual());

            actualizar();
            txtOrigen.setText("");
            txtDestino.setText("");
            txtFechaHora.setText("");
            txtPrecio.setText("");
            lblMensaje.setText("Vuelo Creado");
        } catch (DateTimeParseException ex) {
            lblMensaje.setText("Fecha invalida. Usa dd/MM/yyyy HH:mm");
        } catch (NumberFormatException ex) {
            lblMensaje.setText("El precio debe de ser un número");
        } catch (IllegalArgumentException | SecurityException ex) {
            lblMensaje.setText(ex.getMessage());
        }
    }

    private void cerrarSesion() {
        ventana.setUsuarioActual(null);
        ventana.setReservaActual(null);
        ventana.mostrarPanel(VentanaPrincipal.PANEL_LOGIN);
    }

    private void eliminarVuelo() {
        int fila = tblVuelos.getSelectedRow();
        if (fila == -1) {
            lblMensaje.setText("Selecciona un vuelo");
            return;
        }

        String codigo = (String) tblVuelos.getValueAt(fila, 0);

        try {
            if (ventana.getVuelo().eliminarVuelo(codigo, ventana.getUsuarioActual())) {
                actualizar();
                lblMensaje.setText("Vuelo eliminado");
            } else {
                lblMensaje.setText("No se puede eliminar: tiene asientos reservados o sale en menos de 24 horas");
            }
        } catch (SecurityException ex) {
            lblMensaje.setText(ex.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblVuelos = new javax.swing.JTable();
        txtOrigen = new javax.swing.JTextField();
        txtDestino = new javax.swing.JTextField();
        txtPrecio = new javax.swing.JTextField();
        txtFechaHora = new javax.swing.JTextField();
        lblOrigen = new javax.swing.JLabel();
        lblFechaHora = new javax.swing.JLabel();
        lblDestino = new javax.swing.JLabel();
        lblPrecio = new javax.swing.JLabel();
        cmbTamano = new javax.swing.JComboBox<>();
        lblTamano = new javax.swing.JLabel();
        btnCerrarSesion = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnCrear = new javax.swing.JButton();
        lblMensaje = new javax.swing.JLabel();

        setBackground(new java.awt.Color(45, 45, 48));
        setMaximumSize(new java.awt.Dimension(900, 700));
        setMinimumSize(new java.awt.Dimension(900, 700));

        lblTitulo.setBackground(new java.awt.Color(45, 45, 48));
        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setText("GESTION DE VUELOS");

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
        jScrollPane1.setViewportView(tblVuelos);
        if (tblVuelos.getColumnModel().getColumnCount() > 0) {
            tblVuelos.getColumnModel().getColumn(0).setResizable(false);
            tblVuelos.getColumnModel().getColumn(1).setResizable(false);
            tblVuelos.getColumnModel().getColumn(2).setResizable(false);
            tblVuelos.getColumnModel().getColumn(3).setResizable(false);
            tblVuelos.getColumnModel().getColumn(4).setResizable(false);
        }

        lblOrigen.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblOrigen.setForeground(new java.awt.Color(235, 235, 235));
        lblOrigen.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblOrigen.setText("Origen:");

        lblFechaHora.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblFechaHora.setForeground(new java.awt.Color(235, 235, 235));
        lblFechaHora.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblFechaHora.setText("Fecha/Hora:");

        lblDestino.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblDestino.setForeground(new java.awt.Color(235, 235, 235));
        lblDestino.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblDestino.setText("Destino:");

        lblPrecio.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblPrecio.setForeground(new java.awt.Color(235, 235, 235));
        lblPrecio.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPrecio.setText("Precio:");

        cmbTamano.setBackground(new java.awt.Color(215, 215, 220));
        cmbTamano.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbTamano.setForeground(new java.awt.Color(30, 30, 35));
        cmbTamano.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "PEQUEÑO", "MEDIANO", "GRANDE" }));

        lblTamano.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblTamano.setForeground(new java.awt.Color(235, 235, 235));
        lblTamano.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTamano.setText("Tamaño:");

        btnCerrarSesion.setBackground(new java.awt.Color(215, 215, 220));
        btnCerrarSesion.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnCerrarSesion.setForeground(new java.awt.Color(30, 30, 35));
        btnCerrarSesion.setText("Cerrar Sesion");
        btnCerrarSesion.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);

        btnEliminar.setBackground(new java.awt.Color(215, 215, 220));
        btnEliminar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnEliminar.setForeground(new java.awt.Color(30, 30, 35));
        btnEliminar.setText("Eliminar Vuelo");
        btnEliminar.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);

        btnCrear.setBackground(new java.awt.Color(215, 215, 220));
        btnCrear.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnCrear.setForeground(new java.awt.Color(30, 30, 35));
        btnCrear.setText("Crear Vuelo");
        btnCrear.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);

        lblMensaje.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        lblMensaje.setForeground(new java.awt.Color(230, 90, 90));
        lblMensaje.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(53, 53, 53)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblOrigen, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtOrigen, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(81, 81, 81)
                        .addComponent(lblDestino, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addComponent(txtFechaHora, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblFechaHora, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtDestino, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(81, 81, 81)
                        .addComponent(lblPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(109, 109, 109)
                                .addComponent(btnCrear, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addComponent(lblTamano, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(cmbTamano, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(88, 88, 88))))))
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(318, 318, 318)
                        .addComponent(lblTitulo)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnCerrarSesion, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(52, 52, 52)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 799, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(55, 55, 55)))
                .addContainerGap(63, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(250, 250, 250)
                .addComponent(lblMensaje, javax.swing.GroupLayout.PREFERRED_SIZE, 397, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(42, 42, 42)
                        .addComponent(lblTitulo))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addComponent(btnCerrarSesion, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(31, 31, 31)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtOrigen, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtFechaHora, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblOrigen)
                    .addComponent(lblDestino)
                    .addComponent(cmbTamano, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTamano))
                .addGap(39, 39, 39)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFechaHora)
                    .addComponent(txtDestino, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPrecio)
                    .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCrear, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 37, Short.MAX_VALUE)
                .addComponent(lblMensaje, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(42, 42, 42))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCerrarSesion;
    private javax.swing.JButton btnCrear;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JComboBox<String> cmbTamano;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblDestino;
    private javax.swing.JLabel lblFechaHora;
    private javax.swing.JLabel lblMensaje;
    private javax.swing.JLabel lblOrigen;
    private javax.swing.JLabel lblPrecio;
    private javax.swing.JLabel lblTamano;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JTable tblVuelos;
    private javax.swing.JTextField txtDestino;
    private javax.swing.JTextField txtFechaHora;
    private javax.swing.JTextField txtOrigen;
    private javax.swing.JTextField txtPrecio;
    // End of variables declaration//GEN-END:variables
}
