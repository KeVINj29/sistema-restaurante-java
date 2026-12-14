/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Interfaz;

import Modelo.UserAuthenticator;    
import Modelo.Empleado;
import Modelo.EmpleadoDao;
import Modelo.Empresa;
import Modelo.EmpresaDao;
import Modelo.Productos;
import Modelo.ProductosDao;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import Modelo.MesasDao;
import Modelo.SalasDao;
import Modelo.Salas;
import Modelo.OrderDetail;
import Modelo.OrderDetailDao;
import Modelo.Order;
import Modelo.OrderDao;
import java.sql.Time;
import Modelo.Pedido;
import Modelo.PedidoDao;
import Modelo.Privilegio;
import Modelo.WaitersDao;
import Modelo.CashierDao;
import Modelo.CashRegister;
import Modelo.CashDao;
import Modelo.CookDao;
import Modelo.PrecioDocumentFilter;
import Modelo.Usuario;
import Modelo.UsuarioDao;
import Modelo.Rol;
import Modelo.RolDao;
import java.awt.Color;
import java.util.List;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JTabbedPane;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.JLabel;
import javax.swing.Timer;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 *
 * @author ramir
 */
public class Sistema extends javax.swing.JFrame {

    private UserAuthenticator usuarioLogueado;
    private ProductosDao productsDao = new ProductosDao();
    private OrderDetailDao orderDetailDao = new OrderDetailDao();
    private javax.swing.JComboBox<String> comboCajeroFinalizar;
    private javax.swing.JComboBox<String> comboMeseroFinalizar;
    private javax.swing.JComboBox<String> comboCajaFinalizar;
    private boolean salaSeleccionada = false;
    private boolean mesasSeleccionadas = false;
    private boolean pedidoRealizado = false;
    private RolDao rolDao = new RolDao();
    private Privilegio privilegiosUsuario;

    Productos prod = new Productos();
    ProductosDao prodDao = new ProductosDao();

    DefaultTableModel modelo = new DefaultTableModel();
    DefaultTableModel tmp = new DefaultTableModel();

    Empleado empleado = new Empleado();
    EmpleadoDao empleadoDao = new EmpleadoDao();
    DefaultTableModel modeloEmpleado = new DefaultTableModel();

    Empresa empresa = new Empresa();
    EmpresaDao empresaDao = new EmpresaDao();

    Salas sl = new Salas();
    SalasDao slDao = new SalasDao();
    DefaultTableModel tablaSalas = new DefaultTableModel();

    ProductosDao pDao = new ProductosDao();
    DefaultTableModel modeloTemPlatos = new DefaultTableModel();

    WaitersDao waitersDao = new WaitersDao();
    CashierDao cashierDao = new CashierDao();
    CashDao cashDao = new CashDao();

    UsuarioDao usuarioDao = new UsuarioDao();

    public Sistema(UserAuthenticator log) { // Recibe UserAuthenticator como parámetro
        initComponents();
        this.setLocationRelativeTo(null);
        this.usuarioLogueado = log;

        jTabbedPane1.setEnabledAt(2, false); // Orden
        jTabbedPane1.setEnabledAt(3, false); // Finalizar
        jTabbedPane1.setEnabledAt(getIndexPestana("Finalizar"), false);

        ((javax.swing.text.AbstractDocument) txtPrecioPlato.getDocument()).setDocumentFilter(new PrecioDocumentFilter(txtPrecioPlato));
        txtPrecioPlato.setText("$ 0.00"); // Inicializar con un formato

        ((javax.swing.text.AbstractDocument) SalarioEmpleado.getDocument()).setDocumentFilter(new PrecioDocumentFilter(SalarioEmpleado));
        SalarioEmpleado.setText("$ 0.00"); // Inicializar con el formato

        cargarComboEmpleadosUser();
        CargarDatosEmpresa();
        cargarTablaProductosMenu();
        ListarSalas();
        agregarListenerTablaSalas();
        cargarComboMeseros();
        cargarComboCajeros();
        cargarComboCajas();
        cargarHistorialPedidos();
        cargarUsuariosEnTabla();
        cargarRolesEnComboBox();

        System.out.println("Rol del usuario logueado: " + usuarioLogueado.getRol());
        cbxRol.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selectedRol = (String) cbxRol.getSelectedItem();
                if (selectedRol != null) {
                    cargarPrivilegiosDelRol(selectedRol);
                }
            }
        });

        Timer timer = new Timer(1000, new ActionListener() {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss"); // Formato de la hora

            @Override
            public void actionPerformed(ActionEvent e) {
                lblHoraActual.setText(sdf.format(new Date())); // Obtiene la hora actual y la muestra 
            }
        });
        timer.start();
        if (usuarioLogueado != null) {
            LabelVendedor.setText(usuarioLogueado.getNombre());

        } else {
            System.err.println("Error: No se recibió la información del usuario en Sistema.");
        }

        cargarPrivilegiosDelUsuario();
        aplicarPrivilegios();
        panelSalas();
        ListarSalas();

        TableUsuarios.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent event) {
                if (!event.getValueIsAdjusting() && TableUsuarios.getSelectedRow() != -1) {
                    int filaSeleccionada = TableUsuarios.getSelectedRow();

                    // Verificar si la fila seleccionada es la primera (administrador)
                    if (filaSeleccionada == 0) {
                        JOptionPane.showMessageDialog(Sistema.this, "El usuario administrador no puede ser editado.", "Acción no permitida", JOptionPane.WARNING_MESSAGE);
                        TableUsuarios.clearSelection(); // Deseleccionar la fila
                        btnEditUser.setEnabled(false); // Deshabilitar el botón de editar
                        return; // Salir del listener
                    }

                    // Obtener los datos de la fila seleccionada
                    int idUsuario = (int) TableUsuarios.getValueAt(filaSeleccionada, 0);
                    int empleadoId = (int) TableUsuarios.getValueAt(filaSeleccionada, 1);
                    String nombreUsuario = (String) TableUsuarios.getValueAt(filaSeleccionada, 2);
                    String password = (String) TableUsuarios.getValueAt(filaSeleccionada, 3);

                    // Cargar el nombre del empleado en el JComboBox
                    String nombreEmpleado = empleadoDao.obtenerNombreEmpleadoPorId(empleadoId);
                    if (nombreEmpleado != null) {
                        EmpleadosUser.setSelectedItem(nombreEmpleado);
                    } else {
                        EmpleadosUser.setSelectedIndex(-1);
                    }

                    // Cargar el nombre de usuario y la contraseña en los JTextFields
                    txtNombre.setText(nombreUsuario);
                    txtContraseña.setText(password);

                    // Habilitar el botón de editar
                    btnEditUser.setEnabled(true);
                } else {
                    // Si no hay fila seleccionada, deshabilitar el botón de editar y limpiar los campos
                    btnEditUser.setEnabled(false);
                    limpiarCamposNuevoUsuario(); // método para limpiar los campos
                }
            }
        });

        jTabbedPane1.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                JTabbedPane sourceTabbedPane = (JTabbedPane) e.getSource();
                int selectedIndex = sourceTabbedPane.getSelectedIndex();
                String selectedTabTitle = sourceTabbedPane.getTitleAt(selectedIndex);

                if (selectedTabTitle.equals("Mesas")) {
                    if (!salaSeleccionada) {
                        JOptionPane.showMessageDialog(null, "Por favor, selecciona una sala primero.");
                        sourceTabbedPane.setSelectedIndex(getTabIndex("Salas")); // Volver a "Salas"
                    } else {
                        System.out.println("Cargando mesas para la sala seleccionada...");
                    }
                } else if (selectedTabTitle.equals("Orden")) {
                    if (!mesasSeleccionadas) {
                        JOptionPane.showMessageDialog(null, "Por favor, selecciona mesas primero.");
                        sourceTabbedPane.setSelectedIndex(getTabIndex("Mesas")); // Volver a "Mesas"
                    }
                } else if (selectedTabTitle.equals("Finalizar")) {
                    if (!pedidoRealizado) {
                        JOptionPane.showMessageDialog(null, "Por favor, realiza una orden primero.");
                        sourceTabbedPane.setSelectedIndex(getTabIndex("Orden")); // Volver a "Orden"
                    } else {
                        cargarComboMeseros();
                    }
                } else if (selectedTabTitle.equals("Productos")) {
                    ListarProductos(TableProductos);
                } else if (selectedTabTitle.equals("Empleados")) {
                    ListarEmpleados();
                }
            }
        });
        TableUsuarios1.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent event) {
                if (!event.getValueIsAdjusting()) {
                    int filaSeleccionada = TableUsuarios1.getSelectedRow();
                    if (filaSeleccionada == 0) {
                        JOptionPane.showMessageDialog(Sistema.this, "El usuario administrador no puede ser editado.", "Acción no permitida", JOptionPane.WARNING_MESSAGE);
                        TableUsuarios1.clearSelection(); // Deseleccionar la fila
                        btnEditUser.setEnabled(false); // Deshabilitar el botón de editar
                        return; // Salir del listener sin hacer nada más
                    }

                    if (filaSeleccionada != -1) {
                        // Obtener los valores de la fila seleccionada 
                        String idUsuario = TableUsuarios1.getValueAt(filaSeleccionada, 0).toString();
                        String nombreUsuario = TableUsuarios1.getValueAt(filaSeleccionada, 1).toString();
                        String contrasena = TableUsuarios1.getValueAt(filaSeleccionada, 2).toString();
                        String rol = TableUsuarios1.getValueAt(filaSeleccionada, 3).toString();

                        // Cargar los valores en los campos del formulario de edición de usuarios
                        txtIdEmpleadoEditar.setText(idUsuario); // ID de usuario a editar
                        NomEmpleado.setText(nombreUsuario); // Nombre de usuario
                        SalarioEmpleado.setText(contrasena); // Contraseña (usando SalarioEmpleado JTextField)
                        RolEmpleado.setSelectedItem(rol); // Rol

                        // Habilitar el botón "Editar Usuario"
                        btnEditUser.setEnabled(true); // Reemplaza con el nombre real de tu botón de editar usuario
                    } else {
                        // Si no hay fila seleccionada, deshabilitar el botón "Editar Usuario"
                        btnEditUser.setEnabled(false);
                        // Opcionalmente, limpiar los campos de edición de usuarios
                        txtIdEmpleadoEditar.setText("");
                        NomEmpleado.setText("");
                        SalarioEmpleado.setText("");
                        RolEmpleado.setSelectedIndex(-1);
                    }
                }
            }
        });

    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        btnProductos = new javax.swing.JButton();
        Btnsalas = new javax.swing.JButton();
        btnPedidos = new javax.swing.JButton();
        btnConfig = new javax.swing.JButton();
        LabelVendedor = new javax.swing.JLabel();
        btnUsuarios = new javax.swing.JButton();
        labelLogo = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane5 = new javax.swing.JScrollPane();
        jScrollPane1 = new javax.swing.JScrollPane();
        Salas = new javax.swing.JPanel();
        PanelSalas = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblSalas = new javax.swing.JTable();
        jPanel12 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        txtNombreSala = new javax.swing.JTextField();
        btnRegistrarSala = new javax.swing.JButton();
        btnActualizarSala = new javax.swing.JButton();
        btnNuevoSala = new javax.swing.JButton();
        btnEliminarSala = new javax.swing.JButton();
        txtIdSala = new javax.swing.JTextField();
        jPanel13 = new javax.swing.JPanel();
        jPanel14 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jPanel15 = new javax.swing.JPanel();
        txtMesas = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jScrollPane12 = new javax.swing.JScrollPane();
        PanelMesas = new javax.swing.JPanel();
        SalaNumero = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        jPanel20 = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblTemPlatos = new javax.swing.JTable();
        jButton4 = new javax.swing.JButton();
        txtBuscarProducto = new javax.swing.JTextField();
        jScrollPane8 = new javax.swing.JScrollPane();
        tableMenu = new javax.swing.JTable();
        jLabel5 = new javax.swing.JLabel();
        jScrollPane9 = new javax.swing.JScrollPane();
        txtComentario = new javax.swing.JTextPane();
        jLabel6 = new javax.swing.JLabel();
        totalMenu = new javax.swing.JLabel();
        jButton5 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jButton7 = new javax.swing.JButton();
        txtTempIdSala = new javax.swing.JTextField();
        txtTempNumMesa = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        ActuzalizarPrecio = new javax.swing.JButton();
        Finalizar = new javax.swing.JPanel();
        btnFinalizar = new javax.swing.JButton();
        TotalFinalizar = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jScrollPane10 = new javax.swing.JScrollPane();
        jTable7 = new javax.swing.JTable();
        jLabel12 = new javax.swing.JLabel();
        txtNumMesaFinalizar = new javax.swing.JTextField();
        CajeroFinalizar = new javax.swing.JComboBox<>();
        MeseroFinalizar = new javax.swing.JComboBox<>();
        Caja = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        txtNumSalaFinalizar = new javax.swing.JTextField();
        jLabel19 = new javax.swing.JLabel();
        PanelHIstorialPed = new javax.swing.JPanel();
        jScrollPane11 = new javax.swing.JScrollPane();
        TablePedidos = new javax.swing.JTable();
        jLabel16 = new javax.swing.JLabel();
        PanelDatosEmp = new javax.swing.JPanel();
        jLabel32 = new javax.swing.JLabel();
        jPanel22 = new javax.swing.JPanel();
        jLabel29 = new javax.swing.JLabel();
        txtTelefonoConfig = new javax.swing.JTextField();
        jPanel45 = new javax.swing.JPanel();
        jLabel30 = new javax.swing.JLabel();
        txtDireccionConfig = new javax.swing.JTextField();
        jPanel42 = new javax.swing.JPanel();
        btnActualizarConfig = new javax.swing.JButton();
        jLabel27 = new javax.swing.JLabel();
        txtNomEmpresa = new javax.swing.JTextField();
        jPanel41 = new javax.swing.JPanel();
        jLabel28 = new javax.swing.JLabel();
        jPanel44 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        txtHorarioEntradaH = new javax.swing.JComboBox<>();
        txtHorarioEntradaM = new javax.swing.JComboBox<>();
        txtHorarioSalidaH = new javax.swing.JComboBox<>();
        txtHorarioSalidaM = new javax.swing.JComboBox<>();
        jLabel26 = new javax.swing.JLabel();
        jLabel31 = new javax.swing.JLabel();
        jLabel33 = new javax.swing.JLabel();
        jLabel34 = new javax.swing.JLabel();
        PanelEmpleados = new javax.swing.JPanel();
        jScrollPane7 = new javax.swing.JScrollPane();
        TableUsuarios1 = new javax.swing.JTable();
        jPanel26 = new javax.swing.JPanel();
        jPanel28 = new javax.swing.JPanel();
        jLabel43 = new javax.swing.JLabel();
        jLabel41 = new javax.swing.JLabel();
        NomEmpleado = new javax.swing.JTextField();
        jPanel27 = new javax.swing.JPanel();
        jLabel38 = new javax.swing.JLabel();
        jLabel44 = new javax.swing.JLabel();
        SalarioEmpleado = new javax.swing.JTextField();
        jPanel19 = new javax.swing.JPanel();
        jLabel42 = new javax.swing.JLabel();
        RolEmpleado = new javax.swing.JComboBox<>();
        btnIniciar1 = new javax.swing.JButton();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        btnEliminarEmpl = new javax.swing.JButton();
        btnEditarEmpl = new javax.swing.JButton();
        btnLimpiarEmpl = new javax.swing.JButton();
        txtIdEmpleadoEditar = new javax.swing.JTextField();
        HorarioEntradaH = new javax.swing.JComboBox<>();
        HorarioEntradaM = new javax.swing.JComboBox<>();
        HorarioSalidaH = new javax.swing.JComboBox<>();
        HorarioSalidaM = new javax.swing.JComboBox<>();
        jLabel21 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        PanelProductos = new javax.swing.JPanel();
        jPanel25 = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        txtIdPlato = new javax.swing.JTextField();
        jLabel23 = new javax.swing.JLabel();
        txtNombrePlato = new javax.swing.JTextField();
        jPanel31 = new javax.swing.JPanel();
        jLabel25 = new javax.swing.JLabel();
        txtPrecioPlato = new javax.swing.JTextField();
        jPanel33 = new javax.swing.JPanel();
        btnGuardarPlato = new javax.swing.JButton();
        btnEditarPlato = new javax.swing.JButton();
        btnEliminarPlato = new javax.swing.JButton();
        btnNuevoPlato = new javax.swing.JButton();
        jPanel39 = new javax.swing.JPanel();
        jLabel40 = new javax.swing.JLabel();
        jScrollPane13 = new javax.swing.JScrollPane();
        TableProductos = new javax.swing.JTable();
        PanelUsuarios = new javax.swing.JPanel();
        jScrollPane6 = new javax.swing.JScrollPane();
        TableUsuarios = new javax.swing.JTable();
        jPanel21 = new javax.swing.JPanel();
        btnRegUser = new javax.swing.JButton();
        jLabel45 = new javax.swing.JLabel();
        EmpleadosUser = new javax.swing.JComboBox<>();
        jLabel36 = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        jPanel18 = new javax.swing.JPanel();
        jLabel35 = new javax.swing.JLabel();
        txtContraseña = new javax.swing.JTextField();
        jPanel17 = new javax.swing.JPanel();
        jPanel24 = new javax.swing.JPanel();
        jLabel39 = new javax.swing.JLabel();
        btnElimUser1 = new javax.swing.JButton();
        btnEditUser = new javax.swing.JButton();
        btnLimUser = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jLabel20 = new javax.swing.JLabel();
        jLabel37 = new javax.swing.JLabel();
        privOrd = new javax.swing.JCheckBox();
        privHisP = new javax.swing.JCheckBox();
        privDatEmp = new javax.swing.JCheckBox();
        privConfSal = new javax.swing.JCheckBox();
        privEditProd = new javax.swing.JCheckBox();
        cbxRol = new javax.swing.JComboBox<>();
        btnGuardarPriv = new javax.swing.JButton();
        lblHoraActual = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        cerrarSesion = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setSize(new java.awt.Dimension(50, 50));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(245, 235, 199));

        btnProductos.setBackground(new java.awt.Color(102, 51, 0));
        btnProductos.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        btnProductos.setForeground(new java.awt.Color(255, 255, 255));
        btnProductos.setText("Productos");
        btnProductos.setPreferredSize(new java.awt.Dimension(102, 43));
        btnProductos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProductosActionPerformed(evt);
            }
        });

        Btnsalas.setBackground(new java.awt.Color(102, 51, 0));
        Btnsalas.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        Btnsalas.setForeground(new java.awt.Color(255, 255, 255));
        Btnsalas.setText("Salas");
        Btnsalas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnsalasActionPerformed(evt);
            }
        });

        btnPedidos.setBackground(new java.awt.Color(102, 51, 0));
        btnPedidos.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        btnPedidos.setForeground(new java.awt.Color(255, 255, 255));
        btnPedidos.setText("Historial de pedidos");
        btnPedidos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPedidosActionPerformed(evt);
            }
        });

        btnConfig.setBackground(new java.awt.Color(102, 51, 0));
        btnConfig.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        btnConfig.setForeground(new java.awt.Color(255, 255, 255));
        btnConfig.setText("Datos de la empresa");
        btnConfig.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConfigActionPerformed(evt);
            }
        });

        LabelVendedor.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        LabelVendedor.setForeground(new java.awt.Color(0, 0, 0));
        LabelVendedor.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        LabelVendedor.setText("Administrador");

        btnUsuarios.setBackground(new java.awt.Color(102, 51, 0));
        btnUsuarios.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        btnUsuarios.setForeground(new java.awt.Color(255, 255, 255));
        btnUsuarios.setText("Usuarios");
        btnUsuarios.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUsuariosActionPerformed(evt);
            }
        });

        labelLogo.setToolTipText("");

        jLabel22.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/upscalemedia-transformed (1).png"))); // NOI18N

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(LabelVendedor, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnProductos, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(Btnsalas, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnPedidos, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnConfig, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnUsuarios, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(labelLogo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel22)
                        .addGap(21, 21, 21)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(labelLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel22))
                .addGap(67, 67, 67)
                .addComponent(LabelVendedor)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnProductos, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(45, 45, 45)
                .addComponent(Btnsalas, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(45, 45, 45)
                .addComponent(btnPedidos, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(45, 45, 45)
                .addComponent(btnConfig, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(45, 45, 45)
                .addComponent(btnUsuarios, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(91, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, -30, 200, 750));

        jLabel1.setFont(new java.awt.Font("Rockwell", 1, 48)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setText("CARNITAS ALVIZO");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 0, 540, 90));

        jTabbedPane1.setBackground(new java.awt.Color(102, 51, 0));
        jTabbedPane1.setForeground(new java.awt.Color(255, 255, 255));
        jTabbedPane1.setMinimumSize(new java.awt.Dimension(1070, 605));

        jPanel2.setBackground(new java.awt.Color(245, 235, 199));
        jPanel2.setToolTipText("");
        jPanel2.setMinimumSize(new java.awt.Dimension(0, 0));
        jPanel2.setPreferredSize(new java.awt.Dimension(1060, 570));

        Salas.setBackground(new java.awt.Color(250, 250, 220));
        Salas.setMinimumSize(new java.awt.Dimension(0, 0));
        Salas.setPreferredSize(new java.awt.Dimension(0, 0));
        Salas.setLayout(new java.awt.GridLayout(1, 0));
        jScrollPane1.setViewportView(Salas);

        jScrollPane5.setViewportView(jScrollPane1);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jScrollPane5)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jScrollPane5)
                .addGap(26, 26, 26))
        );

        jTabbedPane1.addTab("Salas", jPanel2);

        PanelSalas.setBackground(new java.awt.Color(250, 250, 220));
        PanelSalas.setBorder(javax.swing.BorderFactory.createMatteBorder(2, 2, 2, 2, new java.awt.Color(0, 0, 0)));
        PanelSalas.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jScrollPane2.setBackground(new java.awt.Color(139, 69, 19));
        jScrollPane2.setForeground(new java.awt.Color(255, 250, 205));

        tblSalas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "ID", "Nombre", "Numero de Mesas"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblSalas);

        PanelSalas.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 80, 490, 470));

        jPanel12.setBackground(new java.awt.Color(245, 235, 199));
        jPanel12.setBorder(javax.swing.BorderFactory.createMatteBorder(3, 3, 3, 3, new java.awt.Color(0, 0, 0)));
        jPanel12.setAlignmentX(0.0F);
        jPanel12.setAlignmentY(0.0F);
        jPanel12.setMaximumSize(new java.awt.Dimension(2147483647, 2147483647));
        jPanel12.setPreferredSize(new java.awt.Dimension(310, 340));
        jPanel12.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Tahoma", 3, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(51, 51, 51));
        jLabel2.setText("Nombre:");
        jPanel12.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 80, -1, -1));

        txtNombreSala.setBackground(new java.awt.Color(245, 235, 199));
        txtNombreSala.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        txtNombreSala.setForeground(new java.awt.Color(51, 51, 51));
        txtNombreSala.setBorder(null);
        txtNombreSala.setCursor(new java.awt.Cursor(java.awt.Cursor.TEXT_CURSOR));
        txtNombreSala.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNombreSalaActionPerformed(evt);
            }
        });
        txtNombreSala.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtNombreSalaKeyTyped(evt);
            }
        });
        jPanel12.add(txtNombreSala, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 70, 190, 30));

        btnRegistrarSala.setBackground(new java.awt.Color(139, 69, 19));
        btnRegistrarSala.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btnRegistrarSala.setForeground(new java.awt.Color(255, 255, 255));
        btnRegistrarSala.setText("Agregar");
        btnRegistrarSala.setMaximumSize(new java.awt.Dimension(35, 36));
        btnRegistrarSala.setMinimumSize(new java.awt.Dimension(35, 36));
        btnRegistrarSala.setPreferredSize(new java.awt.Dimension(35, 36));
        btnRegistrarSala.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarSalaActionPerformed(evt);
            }
        });
        jPanel12.add(btnRegistrarSala, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 230, 120, 40));

        btnActualizarSala.setBackground(new java.awt.Color(139, 69, 19));
        btnActualizarSala.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btnActualizarSala.setForeground(new java.awt.Color(255, 255, 255));
        btnActualizarSala.setText("Actualizar");
        btnActualizarSala.setToolTipText("");
        btnActualizarSala.setMaximumSize(new java.awt.Dimension(35, 35));
        btnActualizarSala.setMinimumSize(new java.awt.Dimension(35, 35));
        btnActualizarSala.setPreferredSize(new java.awt.Dimension(35, 35));
        btnActualizarSala.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnActualizarSalaActionPerformed(evt);
            }
        });
        jPanel12.add(btnActualizarSala, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 230, 120, 40));

        btnNuevoSala.setBackground(new java.awt.Color(139, 69, 19));
        btnNuevoSala.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btnNuevoSala.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevoSala.setText("Nueva Sala");
        btnNuevoSala.setMaximumSize(new java.awt.Dimension(35, 36));
        btnNuevoSala.setMinimumSize(new java.awt.Dimension(35, 36));
        btnNuevoSala.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoSalaActionPerformed(evt);
            }
        });
        jPanel12.add(btnNuevoSala, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 300, 120, 40));

        btnEliminarSala.setBackground(new java.awt.Color(139, 69, 19));
        btnEliminarSala.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btnEliminarSala.setForeground(new java.awt.Color(255, 255, 255));
        btnEliminarSala.setText("Eliminar");
        btnEliminarSala.setMaximumSize(new java.awt.Dimension(35, 35));
        btnEliminarSala.setMinimumSize(new java.awt.Dimension(35, 35));
        btnEliminarSala.setPreferredSize(new java.awt.Dimension(35, 35));
        btnEliminarSala.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarSalaActionPerformed(evt);
            }
        });
        jPanel12.add(btnEliminarSala, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 300, 120, 40));

        txtIdSala.setEditable(false);
        txtIdSala.setBackground(new java.awt.Color(245, 235, 199));
        txtIdSala.setForeground(new java.awt.Color(0, 0, 0));
        txtIdSala.setBorder(null);
        jPanel12.add(txtIdSala, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 50, 24, -1));

        jPanel13.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13);
        jPanel13.setLayout(jPanel13Layout);
        jPanel13Layout.setHorizontalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 190, Short.MAX_VALUE)
        );
        jPanel13Layout.setVerticalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 2, Short.MAX_VALUE)
        );

        jPanel12.add(jPanel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 100, 190, 2));

        jPanel14.setBackground(new java.awt.Color(139, 69, 19));
        jPanel14.setForeground(new java.awt.Color(139, 69, 19));
        jPanel14.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel3.setFont(new java.awt.Font("Rockwell", 1, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 250, 205));
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("Nuevo Sala");
        jPanel14.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 310, 30));

        jPanel12.add(jPanel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 310, 35));

        jPanel15.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel15Layout = new javax.swing.GroupLayout(jPanel15);
        jPanel15.setLayout(jPanel15Layout);
        jPanel15Layout.setHorizontalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 190, Short.MAX_VALUE)
        );
        jPanel15Layout.setVerticalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 2, Short.MAX_VALUE)
        );

        jPanel12.add(jPanel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 170, 190, 2));

        txtMesas.setBackground(new java.awt.Color(245, 235, 199));
        txtMesas.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        txtMesas.setForeground(new java.awt.Color(51, 51, 51));
        txtMesas.setBorder(null);
        txtMesas.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtMesasKeyTyped(evt);
            }
        });
        jPanel12.add(txtMesas, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 140, 190, 30));

        jLabel4.setFont(new java.awt.Font("Tahoma", 3, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(51, 51, 51));
        jLabel4.setText("Mesas:");
        jLabel4.setMinimumSize(new java.awt.Dimension(42, 17));
        jLabel4.setPreferredSize(new java.awt.Dimension(42, 17));
        jPanel12.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 150, 80, -1));

        PanelSalas.add(jPanel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 140, 310, 370));

        jTabbedPane1.addTab("Configuracion Salas", PanelSalas);

        jPanel4.setBackground(new java.awt.Color(245, 235, 199));

        PanelMesas.setBackground(new java.awt.Color(250, 250, 220));
        PanelMesas.setForeground(new java.awt.Color(250, 250, 220));
        PanelMesas.setMinimumSize(new java.awt.Dimension(0, 0));
        PanelMesas.setPreferredSize(new java.awt.Dimension(0, 0));
        PanelMesas.setLayout(new java.awt.GridLayout(1, 0));
        jScrollPane12.setViewportView(PanelMesas);

        SalaNumero.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        SalaNumero.setForeground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane12, javax.swing.GroupLayout.PREFERRED_SIZE, 1030, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(SalaNumero, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 28, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(SalaNumero, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane12, javax.swing.GroupLayout.PREFERRED_SIZE, 520, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(23, 23, 23))
        );

        jTabbedPane1.addTab("Mesas", jPanel4);

        jPanel10.setBackground(new java.awt.Color(250, 250, 220));

        jPanel20.setBackground(new java.awt.Color(250, 250, 220));
        jPanel20.setBorder(javax.swing.BorderFactory.createTitledBorder(""));
        jPanel20.setMinimumSize(new java.awt.Dimension(0, 0));

        jScrollPane4.setPreferredSize(new java.awt.Dimension(456, 406));

        tblTemPlatos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane4.setViewportView(tblTemPlatos);

        jButton4.setBackground(new java.awt.Color(0, 204, 0));
        jButton4.setFont(new java.awt.Font("Arial Black", 1, 24)); // NOI18N
        jButton4.setForeground(new java.awt.Color(255, 255, 255));
        jButton4.setText("+");
        jButton4.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jButton4.setFocusable(false);
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        txtBuscarProducto.setEditable(false);
        txtBuscarProducto.setBackground(new java.awt.Color(255, 255, 255));
        txtBuscarProducto.setForeground(new java.awt.Color(0, 0, 0));
        txtBuscarProducto.setHorizontalAlignment(javax.swing.JTextField.CENTER);

        javax.swing.GroupLayout jPanel20Layout = new javax.swing.GroupLayout(jPanel20);
        jPanel20.setLayout(jPanel20Layout);
        jPanel20Layout.setHorizontalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel20Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 438, Short.MAX_VALUE)
                    .addGroup(jPanel20Layout.createSequentialGroup()
                        .addComponent(txtBuscarProducto, javax.swing.GroupLayout.PREFERRED_SIZE, 350, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton4)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel20Layout.setVerticalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel20Layout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtBuscarProducto, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 449, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jScrollPane8.setBackground(new java.awt.Color(0, 0, 0));
        jScrollPane8.setForeground(new java.awt.Color(0, 0, 0));

        tableMenu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Nombre", "Cantidad", "Precio unitario", "Subtotal", "Comentarios"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.Integer.class, java.lang.Double.class, java.lang.Double.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, true
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tableMenu.setMinimumSize(new java.awt.Dimension(130, 0));
        tableMenu.setRowHeight(23);
        jScrollPane8.setViewportView(tableMenu);

        jLabel5.setBackground(new java.awt.Color(51, 51, 51));
        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(51, 51, 51));
        jLabel5.setText("Comentario:");

        jScrollPane9.setPreferredSize(new java.awt.Dimension(68, 26));

        txtComentario.setBackground(new java.awt.Color(255, 255, 255));
        txtComentario.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(200, 200, 200)));
        txtComentario.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        txtComentario.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtComentarioKeyTyped(evt);
            }
        });
        jScrollPane9.setViewportView(txtComentario);

        jLabel6.setBackground(new java.awt.Color(51, 51, 51));
        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 0, 0));
        jLabel6.setText("Total a Pagar");
        jLabel6.setPreferredSize(new java.awt.Dimension(135, 25));

        totalMenu.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        totalMenu.setForeground(new java.awt.Color(0, 100, 0));
        totalMenu.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        totalMenu.setText("00.00");
        totalMenu.setMaximumSize(new java.awt.Dimension(42, 25));
        totalMenu.setMinimumSize(new java.awt.Dimension(42, 25));
        totalMenu.setPreferredSize(new java.awt.Dimension(42, 25));

        jButton5.setBackground(new java.awt.Color(204, 85, 0));
        jButton5.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        jButton5.setForeground(new java.awt.Color(255, 255, 255));
        jButton5.setText("Realizar Pedido");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        jButton6.setBackground(new java.awt.Color(139, 69, 19));
        jButton6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton6.setForeground(new java.awt.Color(255, 255, 255));
        jButton6.setText("Agregar comentario");
        jButton6.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jButton6.setPreferredSize(new java.awt.Dimension(77, 27));
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });

        jButton7.setBackground(new java.awt.Color(139, 69, 19));
        jButton7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton7.setForeground(new java.awt.Color(255, 255, 255));
        jButton7.setText("Eiminar Producto");
        jButton7.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jButton7.setMaximumSize(new java.awt.Dimension(34, 32));
        jButton7.setMinimumSize(new java.awt.Dimension(34, 32));
        jButton7.setPreferredSize(new java.awt.Dimension(34, 32));
        jButton7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton7ActionPerformed(evt);
            }
        });

        txtTempIdSala.setEditable(false);
        txtTempIdSala.setBackground(new java.awt.Color(255, 255, 255));
        txtTempIdSala.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        txtTempIdSala.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(200, 200, 200)));

        txtTempNumMesa.setEditable(false);
        txtTempNumMesa.setBackground(new java.awt.Color(255, 255, 255));
        txtTempNumMesa.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        txtTempNumMesa.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(200, 200, 200)));

        jLabel7.setBackground(new java.awt.Color(51, 51, 51));
        jLabel7.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(0, 0, 0));
        jLabel7.setText("Sala:");

        jLabel18.setBackground(new java.awt.Color(51, 51, 51));
        jLabel18.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(0, 0, 0));
        jLabel18.setText("Mesa:");

        ActuzalizarPrecio.setBackground(new java.awt.Color(139, 69, 19));
        ActuzalizarPrecio.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        ActuzalizarPrecio.setForeground(new java.awt.Color(255, 255, 255));
        ActuzalizarPrecio.setText("Actualizar");
        ActuzalizarPrecio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ActuzalizarPrecioActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel10Layout.createSequentialGroup()
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel10Layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jScrollPane9, javax.swing.GroupLayout.PREFERRED_SIZE, 380, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 151, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel10Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel10Layout.createSequentialGroup()
                                .addComponent(jButton5)
                                .addGap(39, 39, 39))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel10Layout.createSequentialGroup()
                                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jScrollPane8, javax.swing.GroupLayout.PREFERRED_SIZE, 588, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel10Layout.createSequentialGroup()
                                        .addGap(25, 25, 25)
                                        .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                            .addGroup(jPanel10Layout.createSequentialGroup()
                                                .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(txtTempIdSala, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addGroup(jPanel10Layout.createSequentialGroup()
                                                .addComponent(jLabel18, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(txtTempNumMesa, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                        .addGap(18, 18, 18)
                                        .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(jButton7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(ActuzalizarPrecio, javax.swing.GroupLayout.DEFAULT_SIZE, 165, Short.MAX_VALUE))
                                        .addGap(79, 79, 79)
                                        .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(totalMenu, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel6, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)))))
                .addComponent(jPanel20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap(32, Short.MAX_VALUE)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel10Layout.createSequentialGroup()
                        .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane9, javax.swing.GroupLayout.PREFERRED_SIZE, 83, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel10Layout.createSequentialGroup()
                                .addGap(20, 20, 20)
                                .addComponent(jButton6, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel10Layout.createSequentialGroup()
                                .addGap(12, 12, 12)
                                .addComponent(jLabel5)))
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane8, javax.swing.GroupLayout.PREFERRED_SIZE, 274, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel10Layout.createSequentialGroup()
                                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(totalMenu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel10Layout.createSequentialGroup()
                                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jButton7, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtTempIdSala, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel7))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(txtTempNumMesa, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel18)
                                    .addComponent(ActuzalizarPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(24, 24, 24)
                        .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel20.getAccessibleContext().setAccessibleName("Platos del Dia");

        jTabbedPane1.addTab("Orden", jPanel10);

        Finalizar.setBackground(new java.awt.Color(250, 250, 220));
        Finalizar.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnFinalizar.setBackground(new java.awt.Color(101, 67, 33));
        btnFinalizar.setFont(new java.awt.Font("Rockwell", 1, 24)); // NOI18N
        btnFinalizar.setForeground(new java.awt.Color(255, 250, 205));
        btnFinalizar.setText("Finalizar");
        btnFinalizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFinalizarActionPerformed(evt);
            }
        });
        Finalizar.add(btnFinalizar, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 450, 250, 40));

        TotalFinalizar.setBackground(new java.awt.Color(101, 67, 33));
        TotalFinalizar.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        TotalFinalizar.setForeground(new java.awt.Color(0, 0, 0));
        TotalFinalizar.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        TotalFinalizar.setText("00.00");
        Finalizar.add(TotalFinalizar, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 380, 120, -1));

        jLabel9.setBackground(new java.awt.Color(51, 51, 51));
        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(0, 0, 0));
        jLabel9.setText("Total a Pagar");
        jLabel9.setPreferredSize(new java.awt.Dimension(135, 25));
        Finalizar.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 340, 170, -1));

        jScrollPane10.setPreferredSize(new java.awt.Dimension(456, 406));

        jTable7.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Nombre", "Cantidad", "Precio unitario", "Subtotal"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable7.setMaximumSize(new java.awt.Dimension(2147483647, 0));
        jTable7.setMinimumSize(new java.awt.Dimension(130, 0));
        jTable7.setRowHeight(23);
        jScrollPane10.setViewportView(jTable7);

        Finalizar.add(jScrollPane10, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 10, 610, 560));

        jLabel12.setBackground(new java.awt.Color(0, 0, 0));
        jLabel12.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(51, 51, 51));
        jLabel12.setText("Orden de Sala:");
        Finalizar.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 20, -1, -1));

        txtNumMesaFinalizar.setEditable(false);
        txtNumMesaFinalizar.setBackground(new java.awt.Color(255, 255, 255));
        txtNumMesaFinalizar.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        txtNumMesaFinalizar.setForeground(new java.awt.Color(51, 51, 51));
        txtNumMesaFinalizar.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(200, 200, 200)));
        Finalizar.add(txtNumMesaFinalizar, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 70, 140, 30));

        CajeroFinalizar.setBackground(new java.awt.Color(255, 255, 255));
        CajeroFinalizar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        CajeroFinalizar.setForeground(new java.awt.Color(51, 51, 51));
        CajeroFinalizar.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Cajero" }));
        CajeroFinalizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                CajeroFinalizarActionPerformed(evt);
            }
        });
        Finalizar.add(CajeroFinalizar, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 160, -1, -1));

        MeseroFinalizar.setBackground(new java.awt.Color(255, 255, 255));
        MeseroFinalizar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        MeseroFinalizar.setForeground(new java.awt.Color(0, 0, 0));
        MeseroFinalizar.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Mesero" }));
        Finalizar.add(MeseroFinalizar, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 220, -1, -1));

        Caja.setBackground(new java.awt.Color(255, 255, 255));
        Caja.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        Caja.setForeground(new java.awt.Color(0, 0, 0));
        Caja.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Caja" }));
        Finalizar.add(Caja, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 280, -1, -1));

        jLabel8.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(51, 51, 51));
        jLabel8.setText("Seleccion el mesero que lo atendio:");
        Finalizar.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 220, 330, -1));

        jLabel10.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(51, 51, 51));
        jLabel10.setText("Seleccion el cajero que lo atendio:");
        Finalizar.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 160, 320, -1));

        jLabel11.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(51, 51, 51));
        jLabel11.setText("Selecione la caja en la que se atendio:");
        Finalizar.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 280, 370, -1));

        txtNumSalaFinalizar.setEditable(false);
        txtNumSalaFinalizar.setBackground(new java.awt.Color(255, 255, 255));
        txtNumSalaFinalizar.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        txtNumSalaFinalizar.setForeground(new java.awt.Color(51, 51, 51));
        txtNumSalaFinalizar.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(200, 200, 200)));
        Finalizar.add(txtNumSalaFinalizar, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 20, 140, 30));

        jLabel19.setBackground(new java.awt.Color(0, 0, 0));
        jLabel19.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(51, 51, 51));
        jLabel19.setText("Orden de Mesa:");
        Finalizar.add(jLabel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 70, -1, -1));

        jTabbedPane1.addTab("Finalizar", Finalizar);

        PanelHIstorialPed.setBackground(new java.awt.Color(250, 250, 220));
        PanelHIstorialPed.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        TablePedidos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Sala", "Mesa", "Cajero", "Caja", "Mesero", "Total", "Hora", "Fecha"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        TablePedidos.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        TablePedidos.setRowHeight(23);
        TablePedidos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                TablePedidosMouseClicked(evt);
            }
        });
        jScrollPane11.setViewportView(TablePedidos);

        PanelHIstorialPed.add(jScrollPane11, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 90, 1020, 480));

        jLabel16.setFont(new java.awt.Font("Rockwell", 1, 36)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(0, 0, 0));
        jLabel16.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel16.setText("Historial Pedidos");
        PanelHIstorialPed.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 30, 320, -1));

        jTabbedPane1.addTab("Historial de pedidos", PanelHIstorialPed);

        PanelDatosEmp.setBackground(new java.awt.Color(250, 250, 220));
        PanelDatosEmp.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel32.setBackground(new java.awt.Color(0, 0, 0));
        jLabel32.setFont(new java.awt.Font("Rockwell", 1, 36)); // NOI18N
        jLabel32.setForeground(new java.awt.Color(139, 69, 19));
        jLabel32.setText("DATOS DE LA EMPRESA");
        PanelDatosEmp.add(jLabel32, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 20, -1, -1));

        jPanel22.setBackground(new java.awt.Color(230, 220, 190));
        jPanel22.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel29.setFont(new java.awt.Font("Tahoma", 3, 18)); // NOI18N
        jLabel29.setForeground(new java.awt.Color(139, 69, 19));
        jLabel29.setText("Teléfono");
        jPanel22.add(jLabel29, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 220, 110, -1));

        txtTelefonoConfig.setBackground(new java.awt.Color(255, 255, 255));
        txtTelefonoConfig.setFont(new java.awt.Font("Rockwell", 0, 18)); // NOI18N
        txtTelefonoConfig.setForeground(new java.awt.Color(79, 49, 17));
        txtTelefonoConfig.setBorder(null);
        txtTelefonoConfig.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTelefonoConfigActionPerformed(evt);
            }
        });
        txtTelefonoConfig.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTelefonoConfigKeyTyped(evt);
            }
        });
        jPanel22.add(txtTelefonoConfig, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 250, 320, 30));

        jPanel45.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel45Layout = new javax.swing.GroupLayout(jPanel45);
        jPanel45.setLayout(jPanel45Layout);
        jPanel45Layout.setHorizontalGroup(
            jPanel45Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel45Layout.setVerticalGroup(
            jPanel45Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jPanel22.add(jPanel45, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 280, 320, 2));

        jLabel30.setFont(new java.awt.Font("Tahoma", 3, 18)); // NOI18N
        jLabel30.setForeground(new java.awt.Color(139, 69, 19));
        jLabel30.setText("Dirección");
        jPanel22.add(jLabel30, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 300, 130, -1));

        txtDireccionConfig.setBackground(new java.awt.Color(255, 255, 255));
        txtDireccionConfig.setFont(new java.awt.Font("Rockwell", 0, 14)); // NOI18N
        txtDireccionConfig.setForeground(new java.awt.Color(79, 49, 17));
        txtDireccionConfig.setBorder(null);
        txtDireccionConfig.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtDireccionConfigKeyTyped(evt);
            }
        });
        jPanel22.add(txtDireccionConfig, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 330, 320, 30));

        jPanel42.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel42Layout = new javax.swing.GroupLayout(jPanel42);
        jPanel42.setLayout(jPanel42Layout);
        jPanel42Layout.setHorizontalGroup(
            jPanel42Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel42Layout.setVerticalGroup(
            jPanel42Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jPanel22.add(jPanel42, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 360, 320, 2));

        btnActualizarConfig.setBackground(new java.awt.Color(139, 69, 19));
        btnActualizarConfig.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnActualizarConfig.setForeground(new java.awt.Color(255, 255, 255));
        btnActualizarConfig.setText("Modificar");
        btnActualizarConfig.setBorder(null);
        btnActualizarConfig.setFocusable(false);
        btnActualizarConfig.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnActualizarConfig.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        btnActualizarConfig.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnActualizarConfigActionPerformed(evt);
            }
        });
        jPanel22.add(btnActualizarConfig, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 405, 220, 50));

        jLabel27.setFont(new java.awt.Font("Tahoma", 3, 18)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(139, 69, 19));
        jLabel27.setText("Nombre");
        jPanel22.add(jLabel27, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 20, 80, -1));

        txtNomEmpresa.setBackground(new java.awt.Color(255, 255, 255));
        txtNomEmpresa.setFont(new java.awt.Font("Rockwell", 1, 18)); // NOI18N
        txtNomEmpresa.setForeground(new java.awt.Color(79, 49, 17));
        txtNomEmpresa.setBorder(null);
        txtNomEmpresa.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtNomEmpresaKeyTyped(evt);
            }
        });
        jPanel22.add(txtNomEmpresa, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 50, 320, 30));

        jPanel41.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel41Layout = new javax.swing.GroupLayout(jPanel41);
        jPanel41.setLayout(jPanel41Layout);
        jPanel41Layout.setHorizontalGroup(
            jPanel41Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel41Layout.setVerticalGroup(
            jPanel41Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jPanel22.add(jPanel41, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 80, 320, 2));

        jLabel28.setFont(new java.awt.Font("Tahoma", 3, 18)); // NOI18N
        jLabel28.setForeground(new java.awt.Color(139, 69, 19));
        jLabel28.setText("Horario");
        jPanel22.add(jLabel28, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 100, 80, -1));

        jPanel44.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel44Layout = new javax.swing.GroupLayout(jPanel44);
        jPanel44.setLayout(jPanel44Layout);
        jPanel44Layout.setHorizontalGroup(
            jPanel44Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel44Layout.setVerticalGroup(
            jPanel44Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jPanel22.add(jPanel44, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 180, 320, 2));

        jLabel17.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(0, 0, 0));
        jLabel17.setText("-");
        jPanel22.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 150, -1, -1));

        txtHorarioEntradaH.setBackground(new java.awt.Color(255, 255, 255));
        txtHorarioEntradaH.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        txtHorarioEntradaH.setForeground(new java.awt.Color(79, 49, 17));
        txtHorarioEntradaH.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23" }));
        jPanel22.add(txtHorarioEntradaH, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 150, 60, -1));

        txtHorarioEntradaM.setBackground(new java.awt.Color(255, 255, 255));
        txtHorarioEntradaM.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        txtHorarioEntradaM.setForeground(new java.awt.Color(79, 49, 17));
        txtHorarioEntradaM.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        jPanel22.add(txtHorarioEntradaM, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 150, 70, -1));

        txtHorarioSalidaH.setBackground(new java.awt.Color(255, 255, 255));
        txtHorarioSalidaH.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        txtHorarioSalidaH.setForeground(new java.awt.Color(79, 49, 17));
        txtHorarioSalidaH.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23" }));
        jPanel22.add(txtHorarioSalidaH, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 150, 60, -1));

        txtHorarioSalidaM.setBackground(new java.awt.Color(255, 255, 255));
        txtHorarioSalidaM.setEditable(true);
        txtHorarioSalidaM.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        txtHorarioSalidaM.setForeground(new java.awt.Color(79, 49, 17));
        txtHorarioSalidaM.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        jPanel22.add(txtHorarioSalidaM, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 150, 60, -1));

        jLabel26.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel26.setForeground(new java.awt.Color(0, 0, 0));
        jLabel26.setText("Minutos");
        jPanel22.add(jLabel26, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 130, -1, -1));

        jLabel31.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel31.setForeground(new java.awt.Color(0, 0, 0));
        jLabel31.setText("Hora");
        jPanel22.add(jLabel31, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 130, -1, -1));

        jLabel33.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel33.setForeground(new java.awt.Color(0, 0, 0));
        jLabel33.setText("Hora");
        jPanel22.add(jLabel33, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 130, -1, -1));

        jLabel34.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel34.setForeground(new java.awt.Color(0, 0, 0));
        jLabel34.setText("Minutos");
        jPanel22.add(jLabel34, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 130, -1, -1));

        PanelDatosEmp.add(jPanel22, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 80, 450, 470));

        jTabbedPane1.addTab("Datos de la empresa", PanelDatosEmp);

        PanelEmpleados.setBackground(new java.awt.Color(250, 250, 220));
        PanelEmpleados.setForeground(new java.awt.Color(79, 49, 17));
        PanelEmpleados.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        TableUsuarios1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Id", "Nombre", "Salario", "Rol", "Entrada", "Salida"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        TableUsuarios1.setRowHeight(23);
        jScrollPane7.setViewportView(TableUsuarios1);

        PanelEmpleados.add(jScrollPane7, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 40, 660, 520));

        jPanel26.setBackground(new java.awt.Color(230, 220, 190));
        jPanel26.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel28.setBackground(new java.awt.Color(79, 49, 17));
        jPanel28.setForeground(new java.awt.Color(79, 49, 17));
        jPanel28.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel43.setFont(new java.awt.Font("Rockwell", 1, 18)); // NOI18N
        jLabel43.setForeground(new java.awt.Color(255, 255, 255));
        jLabel43.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel43.setText("Nuevo empleado");
        jPanel28.add(jLabel43, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 0, 310, 35));

        jPanel26.add(jPanel28, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 360, 35));

        jLabel41.setBackground(new java.awt.Color(255, 250, 205));
        jLabel41.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel41.setForeground(new java.awt.Color(79, 49, 17));
        jLabel41.setText("Nombre:");
        jPanel26.add(jLabel41, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 60, -1, -1));

        NomEmpleado.setBackground(new java.awt.Color(255, 255, 255));
        NomEmpleado.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        NomEmpleado.setForeground(new java.awt.Color(51, 51, 51));
        NomEmpleado.setBorder(null);
        NomEmpleado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                NomEmpleadoActionPerformed(evt);
            }
        });
        NomEmpleado.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                NomEmpleadoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                NomEmpleadoKeyTyped(evt);
            }
        });
        jPanel26.add(NomEmpleado, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 80, 300, 30));

        jPanel27.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel27Layout = new javax.swing.GroupLayout(jPanel27);
        jPanel27.setLayout(jPanel27Layout);
        jPanel27Layout.setHorizontalGroup(
            jPanel27Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel27Layout.setVerticalGroup(
            jPanel27Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jPanel26.add(jPanel27, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, 300, 2));

        jLabel38.setBackground(new java.awt.Color(0, 0, 0));
        jLabel38.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel38.setForeground(new java.awt.Color(79, 49, 17));
        jLabel38.setText("Horario");
        jPanel26.add(jLabel38, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 300, 70, -1));

        jLabel44.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel44.setForeground(new java.awt.Color(79, 49, 17));
        jLabel44.setText("Salario");
        jPanel26.add(jLabel44, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 150, 130, -1));

        SalarioEmpleado.setBackground(new java.awt.Color(255, 255, 255));
        SalarioEmpleado.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        SalarioEmpleado.setForeground(new java.awt.Color(51, 51, 51));
        SalarioEmpleado.setBorder(null);
        SalarioEmpleado.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                SalarioEmpleadoKeyTyped(evt);
            }
        });
        jPanel26.add(SalarioEmpleado, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 170, 300, 30));

        jPanel19.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel19Layout = new javax.swing.GroupLayout(jPanel19);
        jPanel19.setLayout(jPanel19Layout);
        jPanel19Layout.setHorizontalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel19Layout.setVerticalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jPanel26.add(jPanel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 200, 300, 2));

        jLabel42.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel42.setForeground(new java.awt.Color(79, 49, 17));
        jLabel42.setText("Rol:");
        jPanel26.add(jLabel42, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 230, 90, -1));

        RolEmpleado.setBackground(new java.awt.Color(255, 255, 255));
        RolEmpleado.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        RolEmpleado.setForeground(new java.awt.Color(51, 51, 51));
        RolEmpleado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Mesero", "Cajero", "Cocinero" }));
        RolEmpleado.setSelectedIndex(-1);
        jPanel26.add(RolEmpleado, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 250, 300, 30));

        btnIniciar1.setBackground(new java.awt.Color(139, 69, 19));
        btnIniciar1.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        btnIniciar1.setForeground(new java.awt.Color(255, 255, 255));
        btnIniciar1.setText("Registrar");
        btnIniciar1.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnIniciar1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIniciar1ActionPerformed(evt);
            }
        });
        jPanel26.add(btnIniciar1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 430, 140, 40));

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(0, 0, 0));
        jLabel14.setText("Entrada:");
        jPanel26.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 340, -1, -1));

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(0, 0, 0));
        jLabel15.setText("Salida:");
        jPanel26.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 380, -1, -1));

        btnEliminarEmpl.setBackground(new java.awt.Color(139, 69, 19));
        btnEliminarEmpl.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        btnEliminarEmpl.setForeground(new java.awt.Color(255, 255, 255));
        btnEliminarEmpl.setText("Eliminar");
        btnEliminarEmpl.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnEliminarEmpl.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarEmplActionPerformed(evt);
            }
        });
        jPanel26.add(btnEliminarEmpl, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 430, 140, 40));

        btnEditarEmpl.setBackground(new java.awt.Color(139, 69, 19));
        btnEditarEmpl.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        btnEditarEmpl.setForeground(new java.awt.Color(255, 255, 255));
        btnEditarEmpl.setText("Editar");
        btnEditarEmpl.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnEditarEmpl.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditarEmplActionPerformed(evt);
            }
        });
        jPanel26.add(btnEditarEmpl, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 480, 140, 40));

        btnLimpiarEmpl.setBackground(new java.awt.Color(139, 69, 19));
        btnLimpiarEmpl.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        btnLimpiarEmpl.setForeground(new java.awt.Color(255, 255, 255));
        btnLimpiarEmpl.setText("Limpiar");
        btnLimpiarEmpl.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnLimpiarEmpl.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarEmplActionPerformed(evt);
            }
        });
        jPanel26.add(btnLimpiarEmpl, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 480, 140, 40));

        txtIdEmpleadoEditar.setBackground(new java.awt.Color(230, 220, 190));
        txtIdEmpleadoEditar.setForeground(new java.awt.Color(230, 220, 190));
        txtIdEmpleadoEditar.setBorder(null);
        jPanel26.add(txtIdEmpleadoEditar, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 50, 40, -1));

        HorarioEntradaH.setBackground(new java.awt.Color(255, 255, 255));
        HorarioEntradaH.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        HorarioEntradaH.setForeground(new java.awt.Color(51, 51, 51));
        HorarioEntradaH.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23" }));
        HorarioEntradaH.setSelectedIndex(-1);
        jPanel26.add(HorarioEntradaH, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 340, -1, -1));

        HorarioEntradaM.setBackground(new java.awt.Color(255, 255, 255));
        HorarioEntradaM.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        HorarioEntradaM.setForeground(new java.awt.Color(51, 51, 51));
        HorarioEntradaM.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        HorarioEntradaM.setSelectedIndex(-1);
        jPanel26.add(HorarioEntradaM, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 340, -1, -1));

        HorarioSalidaH.setBackground(new java.awt.Color(255, 255, 255));
        HorarioSalidaH.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        HorarioSalidaH.setForeground(new java.awt.Color(51, 51, 51));
        HorarioSalidaH.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23" }));
        HorarioSalidaH.setSelectedIndex(-1);
        jPanel26.add(HorarioSalidaH, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 380, -1, -1));

        HorarioSalidaM.setBackground(new java.awt.Color(255, 255, 255));
        HorarioSalidaM.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        HorarioSalidaM.setForeground(new java.awt.Color(51, 51, 51));
        HorarioSalidaM.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "00", "01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31", "32", "33", "34", "35", "36", "37", "38", "39", "40", "41", "42", "43", "44", "45", "46", "47", "48", "49", "50", "51", "52", "53", "54", "55", "56", "57", "58", "59" }));
        HorarioSalidaM.setSelectedIndex(-1);
        jPanel26.add(HorarioSalidaM, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 380, -1, -1));

        jLabel21.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel21.setForeground(new java.awt.Color(0, 0, 0));
        jLabel21.setText("Hora");
        jPanel26.add(jLabel21, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 320, -1, -1));

        jLabel24.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(0, 0, 0));
        jLabel24.setText("Min.");
        jPanel26.add(jLabel24, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 320, -1, -1));

        PanelEmpleados.add(jPanel26, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 40, 360, 520));

        jTabbedPane1.addTab("Empleados", PanelEmpleados);

        PanelProductos.setBackground(new java.awt.Color(250, 250, 220));

        jPanel25.setBackground(new java.awt.Color(230, 220, 190));
        jPanel25.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel13.setBackground(new java.awt.Color(255, 250, 205));
        jLabel13.setFont(new java.awt.Font("Tahoma", 3, 12)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(230, 220, 190));
        jLabel13.setText("ID:");
        jPanel25.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 90, -1, -1));

        txtIdPlato.setEditable(false);
        txtIdPlato.setBackground(new java.awt.Color(230, 220, 190));
        txtIdPlato.setFont(new java.awt.Font("Tahoma", 3, 12)); // NOI18N
        txtIdPlato.setForeground(new java.awt.Color(230, 220, 190));
        txtIdPlato.setBorder(null);
        jPanel25.add(txtIdPlato, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 80, 170, 30));

        jLabel23.setBackground(new java.awt.Color(0, 0, 0));
        jLabel23.setFont(new java.awt.Font("Tahoma", 3, 18)); // NOI18N
        jLabel23.setForeground(new java.awt.Color(153, 51, 0));
        jLabel23.setText("Nombre:");
        jPanel25.add(jLabel23, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 160, -1, -1));

        txtNombrePlato.setBackground(new java.awt.Color(255, 255, 255));
        txtNombrePlato.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        txtNombrePlato.setForeground(new java.awt.Color(51, 51, 51));
        txtNombrePlato.setBorder(null);
        txtNombrePlato.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNombrePlatoActionPerformed(evt);
            }
        });
        txtNombrePlato.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtNombrePlatoKeyTyped(evt);
            }
        });
        jPanel25.add(txtNombrePlato, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 150, 170, 30));

        jPanel31.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel31Layout = new javax.swing.GroupLayout(jPanel31);
        jPanel31.setLayout(jPanel31Layout);
        jPanel31Layout.setHorizontalGroup(
            jPanel31Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel31Layout.setVerticalGroup(
            jPanel31Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jPanel25.add(jPanel31, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 180, 170, 2));

        jLabel25.setFont(new java.awt.Font("Tahoma", 3, 18)); // NOI18N
        jLabel25.setForeground(new java.awt.Color(153, 51, 0));
        jLabel25.setText("Precio:");
        jPanel25.add(jLabel25, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 220, -1, -1));

        txtPrecioPlato.setBackground(new java.awt.Color(255, 255, 255));
        txtPrecioPlato.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        txtPrecioPlato.setForeground(new java.awt.Color(51, 51, 51));
        txtPrecioPlato.setBorder(null);
        txtPrecioPlato.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtPrecioPlatoKeyTyped(evt);
            }
        });
        jPanel25.add(txtPrecioPlato, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 210, 170, 30));

        jPanel33.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel33Layout = new javax.swing.GroupLayout(jPanel33);
        jPanel33.setLayout(jPanel33Layout);
        jPanel33Layout.setHorizontalGroup(
            jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel33Layout.setVerticalGroup(
            jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jPanel25.add(jPanel33, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 240, 170, 2));

        btnGuardarPlato.setBackground(new java.awt.Color(79, 49, 17));
        btnGuardarPlato.setFont(new java.awt.Font("Rockwell", 0, 14)); // NOI18N
        btnGuardarPlato.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardarPlato.setText("Agregar");
        btnGuardarPlato.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarPlatoActionPerformed(evt);
            }
        });
        jPanel25.add(btnGuardarPlato, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 300, 110, 50));

        btnEditarPlato.setBackground(new java.awt.Color(79, 49, 17));
        btnEditarPlato.setFont(new java.awt.Font("Rockwell", 0, 14)); // NOI18N
        btnEditarPlato.setForeground(new java.awt.Color(255, 255, 255));
        btnEditarPlato.setText("Editar");
        btnEditarPlato.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditarPlatoActionPerformed(evt);
            }
        });
        jPanel25.add(btnEditarPlato, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 300, 110, 50));

        btnEliminarPlato.setBackground(new java.awt.Color(79, 49, 17));
        btnEliminarPlato.setFont(new java.awt.Font("Rockwell", 0, 14)); // NOI18N
        btnEliminarPlato.setForeground(new java.awt.Color(255, 255, 255));
        btnEliminarPlato.setText("Eliminar");
        btnEliminarPlato.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarPlatoActionPerformed(evt);
            }
        });
        jPanel25.add(btnEliminarPlato, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 390, 110, 50));

        btnNuevoPlato.setBackground(new java.awt.Color(79, 49, 17));
        btnNuevoPlato.setFont(new java.awt.Font("Rockwell", 0, 14)); // NOI18N
        btnNuevoPlato.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevoPlato.setText("Nuevo");
        btnNuevoPlato.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoPlatoActionPerformed(evt);
            }
        });
        jPanel25.add(btnNuevoPlato, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 390, 110, 50));

        jPanel39.setBackground(new java.awt.Color(79, 49, 17));

        jLabel40.setFont(new java.awt.Font("Rockwell", 1, 18)); // NOI18N
        jLabel40.setForeground(new java.awt.Color(255, 250, 205));
        jLabel40.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel40.setText("Productos");

        javax.swing.GroupLayout jPanel39Layout = new javax.swing.GroupLayout(jPanel39);
        jPanel39.setLayout(jPanel39Layout);
        jPanel39Layout.setHorizontalGroup(
            jPanel39Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel40, javax.swing.GroupLayout.DEFAULT_SIZE, 290, Short.MAX_VALUE)
        );
        jPanel39Layout.setVerticalGroup(
            jPanel39Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel39Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel40, javax.swing.GroupLayout.DEFAULT_SIZE, 38, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel25.add(jPanel39, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 290, 50));

        TableProductos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "NOMBRE", "PRECIO"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        TableProductos.setRowHeight(23);
        TableProductos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                TableProductosMouseClicked(evt);
            }
        });
        jScrollPane13.setViewportView(TableProductos);

        javax.swing.GroupLayout PanelProductosLayout = new javax.swing.GroupLayout(PanelProductos);
        PanelProductos.setLayout(PanelProductosLayout);
        PanelProductosLayout.setHorizontalGroup(
            PanelProductosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelProductosLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jPanel25, javax.swing.GroupLayout.PREFERRED_SIZE, 289, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addComponent(jScrollPane13, javax.swing.GroupLayout.DEFAULT_SIZE, 729, Short.MAX_VALUE)
                .addGap(18, 18, 18))
        );
        PanelProductosLayout.setVerticalGroup(
            PanelProductosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PanelProductosLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(PanelProductosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(PanelProductosLayout.createSequentialGroup()
                        .addComponent(jScrollPane13)
                        .addContainerGap())
                    .addGroup(PanelProductosLayout.createSequentialGroup()
                        .addComponent(jPanel25, javax.swing.GroupLayout.DEFAULT_SIZE, 543, Short.MAX_VALUE)
                        .addGap(25, 25, 25))))
        );

        jTabbedPane1.addTab("Productos", PanelProductos);

        PanelUsuarios.setBackground(new java.awt.Color(250, 250, 220));
        PanelUsuarios.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        TableUsuarios.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Id", "Id Empleado", "Nom. Usuario", "Contraseña"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        TableUsuarios.setRowHeight(23);
        jScrollPane6.setViewportView(TableUsuarios);

        PanelUsuarios.add(jScrollPane6, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 40, 360, 520));

        jPanel21.setBackground(new java.awt.Color(230, 220, 190));
        jPanel21.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnRegUser.setBackground(new java.awt.Color(139, 69, 19));
        btnRegUser.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        btnRegUser.setForeground(new java.awt.Color(255, 255, 255));
        btnRegUser.setText("Registrar");
        btnRegUser.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnRegUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegUserActionPerformed(evt);
            }
        });
        jPanel21.add(btnRegUser, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 350, 110, 50));

        jLabel45.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel45.setForeground(new java.awt.Color(51, 51, 51));
        jLabel45.setText("Empleado:");
        jPanel21.add(jLabel45, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 60, -1, -1));

        EmpleadosUser.setBackground(new java.awt.Color(255, 255, 255));
        EmpleadosUser.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        EmpleadosUser.setForeground(new java.awt.Color(51, 51, 51));
        EmpleadosUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                EmpleadosUserActionPerformed(evt);
            }
        });
        jPanel21.add(EmpleadosUser, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 90, 300, 30));

        jLabel36.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel36.setForeground(new java.awt.Color(51, 51, 51));
        jLabel36.setText("Nombre Usuario:");
        jPanel21.add(jLabel36, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 150, -1, -1));

        txtNombre.setBackground(new java.awt.Color(255, 255, 255));
        txtNombre.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        txtNombre.setForeground(new java.awt.Color(51, 51, 51));
        txtNombre.setBorder(null);
        jPanel21.add(txtNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 180, 300, 30));

        jPanel18.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel18Layout = new javax.swing.GroupLayout(jPanel18);
        jPanel18.setLayout(jPanel18Layout);
        jPanel18Layout.setHorizontalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
        jPanel18Layout.setVerticalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 2, Short.MAX_VALUE)
        );

        jPanel21.add(jPanel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 210, 300, 2));

        jLabel35.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel35.setForeground(new java.awt.Color(51, 51, 51));
        jLabel35.setText("Password");
        jPanel21.add(jLabel35, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 240, 130, -1));

        txtContraseña.setBackground(new java.awt.Color(255, 255, 255));
        txtContraseña.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        txtContraseña.setForeground(new java.awt.Color(51, 51, 51));
        txtContraseña.setBorder(null);
        jPanel21.add(txtContraseña, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 270, 300, 30));

        jPanel17.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout jPanel17Layout = new javax.swing.GroupLayout(jPanel17);
        jPanel17.setLayout(jPanel17Layout);
        jPanel17Layout.setHorizontalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
        jPanel17Layout.setVerticalGroup(
            jPanel17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 2, Short.MAX_VALUE)
        );

        jPanel21.add(jPanel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 300, 300, 2));

        jPanel24.setBackground(new java.awt.Color(139, 69, 19));
        jPanel24.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel39.setFont(new java.awt.Font("Rockwell", 1, 18)); // NOI18N
        jLabel39.setForeground(new java.awt.Color(255, 255, 255));
        jLabel39.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel39.setText("Nuevo Usuario");
        jPanel24.add(jLabel39, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 0, 310, 35));

        jPanel21.add(jPanel24, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 360, 35));

        btnElimUser1.setBackground(new java.awt.Color(139, 69, 19));
        btnElimUser1.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        btnElimUser1.setForeground(new java.awt.Color(255, 255, 255));
        btnElimUser1.setText("Eliminar");
        btnElimUser1.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnElimUser1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnElimUser1ActionPerformed(evt);
            }
        });
        jPanel21.add(btnElimUser1, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 350, 110, 50));

        btnEditUser.setBackground(new java.awt.Color(139, 69, 19));
        btnEditUser.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        btnEditUser.setForeground(new java.awt.Color(255, 255, 255));
        btnEditUser.setText("Editar");
        btnEditUser.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnEditUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditUserActionPerformed(evt);
            }
        });
        jPanel21.add(btnEditUser, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 420, 110, 50));

        btnLimUser.setBackground(new java.awt.Color(139, 69, 19));
        btnLimUser.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        btnLimUser.setForeground(new java.awt.Color(255, 255, 255));
        btnLimUser.setText("Limpiar");
        btnLimUser.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnLimUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimUserActionPerformed(evt);
            }
        });
        jPanel21.add(btnLimUser, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 420, 110, 50));

        PanelUsuarios.add(jPanel21, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 40, 360, 520));

        jPanel3.setBackground(new java.awt.Color(230, 220, 190));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel20.setBackground(new java.awt.Color(51, 51, 51));
        jLabel20.setFont(new java.awt.Font("Rockwell", 1, 24)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(51, 51, 51));
        jLabel20.setText("Privilegios de roles");
        jPanel3.add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 30, 240, -1));

        jLabel37.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel37.setForeground(new java.awt.Color(0, 0, 0));
        jLabel37.setText("Rol:");
        jPanel3.add(jLabel37, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 90, 60, -1));

        privOrd.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        privOrd.setForeground(new java.awt.Color(51, 51, 51));
        privOrd.setText("Ordenes");
        jPanel3.add(privOrd, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 180, -1, -1));

        privHisP.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        privHisP.setForeground(new java.awt.Color(51, 51, 51));
        privHisP.setText("Historial Pedidos");
        privHisP.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                privHisPActionPerformed(evt);
            }
        });
        jPanel3.add(privHisP, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 210, -1, -1));

        privDatEmp.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        privDatEmp.setForeground(new java.awt.Color(51, 51, 51));
        privDatEmp.setText("Moficacion de datos de la empresa");
        jPanel3.add(privDatEmp, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 240, -1, -1));

        privConfSal.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        privConfSal.setForeground(new java.awt.Color(51, 51, 51));
        privConfSal.setText("Configuracion de salas y mesas");
        jPanel3.add(privConfSal, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 270, -1, -1));

        privEditProd.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        privEditProd.setForeground(new java.awt.Color(51, 51, 51));
        privEditProd.setText("Edicion de productos");
        jPanel3.add(privEditProd, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 300, -1, -1));

        cbxRol.setBackground(new java.awt.Color(255, 255, 255));
        cbxRol.setFont(new java.awt.Font("Rockwell", 1, 14)); // NOI18N
        cbxRol.setForeground(new java.awt.Color(139, 69, 19));
        cbxRol.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Mesero", "Cajero", "Cocinero" }));
        cbxRol.setSelectedIndex(-1);
        jPanel3.add(cbxRol, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 110, 260, 30));

        btnGuardarPriv.setBackground(new java.awt.Color(144, 238, 144));
        btnGuardarPriv.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnGuardarPriv.setForeground(new java.awt.Color(51, 51, 51));
        btnGuardarPriv.setText("Guardar");
        btnGuardarPriv.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarPrivActionPerformed(evt);
            }
        });
        jPanel3.add(btnGuardarPriv, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 360, -1, -1));

        PanelUsuarios.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(780, 40, 280, 520));

        jTabbedPane1.addTab("Usuarios", PanelUsuarios);

        getContentPane().add(jTabbedPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 95, 1080, 620));

        lblHoraActual.setBackground(new java.awt.Color(255, 255, 255));
        lblHoraActual.setFont(new java.awt.Font("Consolas", 1, 24)); // NOI18N
        lblHoraActual.setForeground(new java.awt.Color(0, 0, 0));
        getContentPane().add(lblHoraActual, new org.netbeans.lib.awtextra.AbsoluteConstraints(1140, 70, -1, -1));

        jPanel5.setBackground(new java.awt.Color(245, 235, 199));

        cerrarSesion.setBackground(new java.awt.Color(204, 0, 0));
        cerrarSesion.setFont(new java.awt.Font("Rockwell", 1, 18)); // NOI18N
        cerrarSesion.setForeground(new java.awt.Color(255, 255, 255));
        cerrarSesion.setText("Cerrar sesion");
        cerrarSesion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cerrarSesionActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(918, Short.MAX_VALUE)
                .addComponent(cerrarSesion)
                .addContainerGap())
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(cerrarSesion)
                .addContainerGap(91, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 0, 1080, 130));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnProductosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProductosActionPerformed
        int productosIndex = getTabIndex("Productos"); // Obtener el índice de la pestaña "Productos"
        if (productosIndex != -1 && jTabbedPane1.isEnabledAt(productosIndex)) {
            jTabbedPane1.setSelectedIndex(productosIndex);
            ListarProductos(TableProductos);
        } else {

            JOptionPane.showMessageDialog(this, "No tienes permiso para acceder a la sección de Productos.", "Acceso Denegado", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnProductosActionPerformed

    private void TablePedidosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_TablePedidosMouseClicked

    }//GEN-LAST:event_TablePedidosMouseClicked

    private void btnActualizarConfigActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarConfigActionPerformed
        String nombre = txtNomEmpresa.getText();
        String direccion = txtDireccionConfig.getText();
        String telefono = txtTelefonoConfig.getText().trim(); // Obtener el teléfono y eliminar espacios
        String horaEntrada = (String) txtHorarioEntradaH.getSelectedItem();
        String minutoEntrada = (String) txtHorarioEntradaM.getSelectedItem();
        String horaSalida = (String) txtHorarioSalidaH.getSelectedItem();
        String minutoSalida = (String) txtHorarioSalidaM.getSelectedItem();

        // Formatear las cadenas de horario para la base de datos (incluyendo los segundos)
        String horarioEntradaCompleto = horaEntrada + ":" + minutoEntrada + ":00";
        String horarioSalidaCompleto = horaSalida + ":" + minutoSalida + ":00";

        // Expresión regular para validar el formato HH:MM:SS
        String formatoHora = "^([01]\\d|2[0-3]):([0-5]\\d):([0-5]\\d)$";

        if (!horarioEntradaCompleto.matches(formatoHora)) {
            JOptionPane.showMessageDialog(this, "El horario de entrada debe tener el formato HH:MM:SS.", "Error de formato", JOptionPane.ERROR_MESSAGE);
            return; // Detiene la ejecución del método si el formato es incorrecto
        }

        if (!horarioSalidaCompleto.matches(formatoHora)) {
            JOptionPane.showMessageDialog(this, "El horario de salida debe tener el formato HH:MM:SS.", "Error de formato", JOptionPane.ERROR_MESSAGE);
            return; // Detiene la ejecución del método si el formato es incorrecto
        }

        // Validar que el número de teléfono tenga 10 dígitos y solo contenga números
        if (!telefono.matches("^[0-9]{10}$")) {
            JOptionPane.showMessageDialog(this, "El número de teléfono debe tener 10 dígitos y solo contener números.", "Error de formato", JOptionPane.ERROR_MESSAGE);
            return; // Detiene la ejecución si el formato del teléfono es incorrecto
        }

        Empresa empresaModificada = new Empresa();
        empresaModificada.setId(3); // Establece el ID explícitamente a 3
        empresaModificada.setNombre(nombre);
        empresaModificada.setDireccion(direccion);
        empresaModificada.setHorarioEntrada(horarioEntradaCompleto);
        empresaModificada.setHorarioSalida(horarioSalidaCompleto);
        empresaModificada.setTelefono(telefono);

        if (empresaDao.modificarDatosEmpresa(empresaModificada)) {
            JOptionPane.showMessageDialog(this, "Datos de la empresa actualizados correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            CargarDatosEmpresa(); // Recarga los datos para actualizar la interfaz
        } else {
            JOptionPane.showMessageDialog(this, "Error al actualizar los datos de la empresa.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnActualizarConfigActionPerformed

    private void btnRegUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegUserActionPerformed
        String nombreEmpleadoSeleccionado = EmpleadosUser.getSelectedItem().toString();
        String nombreUsuario = txtNombre.getText();
        String contraseña = txtContraseña.getText();

        EmpleadoDao empleadoDao = new EmpleadoDao();
        int empleadoId = empleadoDao.obtenerIdEmpleadoPorNombre(nombreEmpleadoSeleccionado);

        if (empleadoId != -1) {
            UsuarioDao usuarioDao = new UsuarioDao();

            // Verificar si ya existe un usuario con el mismo empleadoId
            if (usuarioDao.existeUsuarioConEmpleadoId(empleadoId)) {
                JOptionPane.showMessageDialog(this, "Ya existe un usuario registrado con este empleado.", "Error", JOptionPane.ERROR_MESSAGE);
                return; // Detener el proceso de registro
            }

            // Verificar si ya existe un usuario con el mismo nombre de usuario
            if (usuarioDao.existeUsuarioConNombreUsuario(nombreUsuario)) {
                JOptionPane.showMessageDialog(this, "El nombre de usuario ya existe. Por favor, elige otro.", "Error", JOptionPane.ERROR_MESSAGE);
                return; // Detener el proceso de registro
            }

            // Si no existen usuarios con el mismo empleadoId o nombre de usuario, proceder con el registro
            Usuario nuevoUsuario = new Usuario();
            nuevoUsuario.setEmpleadoId(empleadoId);
            nuevoUsuario.setNombreUsuario(nombreUsuario);
            nuevoUsuario.setPassword(contraseña);

            if (usuarioDao.RegistrarUsuario(nuevoUsuario)) {
                JOptionPane.showMessageDialog(this, "Usuario registrado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarUsuariosEnTabla();
                txtNombre.setText("");
                txtContraseña.setText("");
                EmpleadosUser.setSelectedIndex(0);
            } else {
                JOptionPane.showMessageDialog(this, "Error al registrar el usuario.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo obtener el ID del empleado seleccionado.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnRegUserActionPerformed

    private void txtNombrePlatoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNombrePlatoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNombrePlatoActionPerformed

    private void txtPrecioPlatoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPrecioPlatoKeyTyped
        char c = evt.getKeyChar();
        if (Character.isLowerCase(c)) {
            evt.consume(); // Consume el evento, evitando que el carácter se muestre
        }
    }//GEN-LAST:event_txtPrecioPlatoKeyTyped

    private void btnGuardarPlatoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarPlatoActionPerformed
        if (!txtNombrePlato.getText().isEmpty() && !txtPrecioPlato.getText().isEmpty()) {
            String nombrePlato = txtNombrePlato.getText().trim(); // Obtener el nombre y eliminar espacios en blanco

            // Verificar si ya existe un producto con el mismo nombre
            if (prodDao.existeProductoConNombre(nombrePlato)) {
                JOptionPane.showMessageDialog(null, "Ya existe un producto registrado con el nombre: " + nombrePlato, "Error de duplicado", JOptionPane.ERROR_MESSAGE);
                return; // Detener el proceso de registro
            }

            prod.setName(nombrePlato);
            try {
                PrecioDocumentFilter filter = (PrecioDocumentFilter) ((javax.swing.text.AbstractDocument) txtPrecioPlato.getDocument()).getDocumentFilter();
                double precioPlato = filter.getPrecioValue();
                prod.setPrice(precioPlato);

                // No necesitamos asignar supplier_id ni description por ahora
                if (prodDao.registrar(prod)) { // Cambiar Registrar a registrar
                    JOptionPane.showMessageDialog(null, "Producto Registrado");
                    ListarProductos(TableProductos);
                    LimpiarProductos();
                } else {
                    JOptionPane.showMessageDialog(null, "Error al registrar el producto");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "El precio debe ser un número válido");
            }
        } else {
            JOptionPane.showMessageDialog(null, "Los campos de Nombre y Precio son obligatorios");
        }
    }//GEN-LAST:event_btnGuardarPlatoActionPerformed

    private void btnEditarPlatoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarPlatoActionPerformed
        if (txtIdPlato.getText().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Seleccione una fila para editar");
        } else {
            if (!txtNombrePlato.getText().isEmpty() && !txtPrecioPlato.getText().isEmpty()) {
                Modelo.Productos prod = new Modelo.Productos(); // Asegúrate de usar tu clase Modelo.Productos
                prod.setName(txtNombrePlato.getText());
                try {
                    PrecioDocumentFilter filter = (PrecioDocumentFilter) ((javax.swing.text.AbstractDocument) txtPrecioPlato.getDocument()).getDocumentFilter();
                    double precioPlato = filter.getPrecioValue();
                    prod.setPrice(precioPlato);
                    prod.setId(Integer.parseInt(txtIdPlato.getText()));

                    ProductosDao prodDao = new ProductosDao();
                    if (prodDao.modificar(prod)) { // Llamar al método modificar (con 'm' minúscula)
                        JOptionPane.showMessageDialog(null, "Producto Modificado");
                        ListarProductos(TableProductos);
                        LimpiarProductos();
                    } else {
                        JOptionPane.showMessageDialog(null, "Error al modificar el producto");
                    }
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(null, "El precio debe ser un número válido");
                }
            } else {
                JOptionPane.showMessageDialog(null, "Los campos de Nombre y Precio son obligatorios");
            }
        }
    }//GEN-LAST:event_btnEditarPlatoActionPerformed

    private void btnEliminarPlatoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarPlatoActionPerformed
        if (txtIdPlato.getText().isEmpty()) { // Usamos txtIdPlato para verificar si se seleccionó una fila
            JOptionPane.showMessageDialog(null, "Selecciona una fila para eliminar");
        } else {
            int pregunta = JOptionPane.showConfirmDialog(null, "¿Está seguro de eliminar este producto?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
            if (pregunta == JOptionPane.YES_OPTION) {
                try {
                    int id = Integer.parseInt(txtIdPlato.getText()); // Obtenemos el ID de txtIdPlato
                    ProductosDao prodDao = new ProductosDao();
                    if (prodDao.eliminar(id)) { // Cambiar Eliminar a eliminar
                        JOptionPane.showMessageDialog(null, "Producto Eliminado");
                        ListarProductos(TableProductos);
                        LimpiarProductos();
                    } else {
                        JOptionPane.showMessageDialog(null, "Error al eliminar el producto");
                    }
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(null, "ID de producto inválido");
                }
            }
        }

    }//GEN-LAST:event_btnEliminarPlatoActionPerformed

    private void btnNuevoPlatoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoPlatoActionPerformed
        LimpiarProductos();
    }//GEN-LAST:event_btnNuevoPlatoActionPerformed

    private void TableProductosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_TableProductosMouseClicked
        int fila = TableProductos.rowAtPoint(evt.getPoint());
        if (fila >= 0) { // Asegurarse de que se hizo clic en una fila válida
            txtIdPlato.setText(TableProductos.getValueAt(fila, 0).toString()); // <--- Esta línea faltaba para el ID
            txtNombrePlato.setText(TableProductos.getValueAt(fila, 1).toString());
            txtPrecioPlato.setText(TableProductos.getValueAt(fila, 2).toString());

        }
    }//GEN-LAST:event_TableProductosMouseClicked

    private void btnUsuariosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUsuariosActionPerformed
        int usuariosIndex = getTabIndex("Usuarios"); // Obtener el índice de la pestaña "Usuarios"
        if (usuariosIndex != -1 && jTabbedPane1.isEnabledAt(usuariosIndex)) {
            jTabbedPane1.setSelectedIndex(usuariosIndex);
        } else {
            JOptionPane.showMessageDialog(this, "No tienes permiso para acceder a la sección de Usuarios.", "Acceso Denegado", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnUsuariosActionPerformed

    private void btnConfigActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConfigActionPerformed
        int configIndex = getTabIndex("Datos de la empresa"); // Obtener el índice de la pestaña "Configuracion Salas"
        if (configIndex != -1 && jTabbedPane1.isEnabledAt(configIndex)) {
            jTabbedPane1.setSelectedIndex(configIndex);
        } else {
            JOptionPane.showMessageDialog(this, "No tienes permiso para acceder a la sección de Configuración.", "Acceso Denegado", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnConfigActionPerformed

    private void btnIniciar1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIniciar1ActionPerformed
        if (!NomEmpleado.getText().isEmpty() && !SalarioEmpleado.getText().isEmpty() && RolEmpleado.getSelectedItem() != null && HorarioEntradaH.getSelectedItem() != null && HorarioEntradaM.getSelectedItem() != null && HorarioSalidaH.getSelectedItem() != null && HorarioSalidaM.getSelectedItem() != null) {
            String nombreEmpleado = NomEmpleado.getText().trim();
            String horaEntrada = (String) HorarioEntradaH.getSelectedItem();
            String minutoEntrada = (String) HorarioEntradaM.getSelectedItem();
            String horaSalida = (String) HorarioSalidaH.getSelectedItem();
            String minutoSalida = (String) HorarioSalidaM.getSelectedItem();

            // Formatear las cadenas de horario
            String horarioEntrada = horaEntrada + ":" + minutoEntrada + ":00";
            String horarioSalida = horaSalida + ":" + minutoSalida + ":00";

            // Validar que el nombre solo contenga letras y espacios
            if (!nombreEmpleado.matches("^[a-zA-Z\\s]+$")) {
                JOptionPane.showMessageDialog(null, "El nombre del empleado solo puede contener letras y espacios.", "Error de formato", JOptionPane.ERROR_MESSAGE);
                return; // Detener el proceso de registro
            }

            EmpleadoDao empleadoDao = new EmpleadoDao();

            // Verificar si los horarios son iguales
            if (horarioEntrada.equals(horarioSalida)) {
                JOptionPane.showMessageDialog(null, "El horario de entrada y salida no pueden ser iguales.", "Error de horario", JOptionPane.ERROR_MESSAGE);
                return; // Detener el proceso de registro
            }

            // Verificar si ya existe un empleado con el mismo nombre
            if (empleadoDao.existeEmpleadoConNombre(nombreEmpleado)) {
                JOptionPane.showMessageDialog(null, "Ya existe un empleado registrado con el nombre: " + nombreEmpleado, "Error de duplicado", JOptionPane.ERROR_MESSAGE);
                return; // Detener el proceso de registro
            }

            Empleado empleado = new Empleado();
            empleado.setNombre(nombreEmpleado);
            try {
                PrecioDocumentFilter salarioFilter = (PrecioDocumentFilter) ((javax.swing.text.AbstractDocument) SalarioEmpleado.getDocument()).getDocumentFilter();
                double salarioEmpleado = salarioFilter.getPrecioValue();
                empleado.setSalario((int) salarioEmpleado); // Convertir a int después de obtener el valor

                empleado.setRol(RolEmpleado.getSelectedItem().toString());
                empleado.setHorarioEntrada(horarioEntrada);
                empleado.setHorarioSalida(horarioSalida);

                // Validar el formato de la hora de entrada (ya formateada)
                if (!horarioEntrada.matches("^([01]\\d|2[0-3]):([0-5]\\d):([0-5]\\d)$")) {
                    JOptionPane.showMessageDialog(null, "Formato de hora de entrada inválido. Debe ser HH:mm:ss");
                    return;
                }

                // Validar el formato de la hora de salida (ya formateada)
                if (!horarioSalida.matches("^([01]\\d|2[0-3]):([0-5]\\d):([0-5]\\d)$")) {
                    JOptionPane.showMessageDialog(null, "Formato de hora de salida inválido. Debe ser HH:mm:ss");
                    return;
                }

                if (empleadoDao.Registrar(empleado)) {
                    JOptionPane.showMessageDialog(null, "Empleado Registrado");

                    int idEmpleadoRegistrado = empleadoDao.obtenerUltimoIdRegistrado();

                    String rolSeleccionado = RolEmpleado.getSelectedItem().toString();
                    switch (rolSeleccionado.toLowerCase()) {
                        case "mesero":
                            WaitersDao waitersDao = new WaitersDao();
                            waitersDao.RegistrarWaiter(idEmpleadoRegistrado);
                            break;
                        case "cajero":
                            CashierDao cashierDao = new CashierDao();
                            cashierDao.RegistrarCashier(idEmpleadoRegistrado);
                            break;
                        case "cocinero":
                            CookDao cookDao = new CookDao();
                            cookDao.RegistrarCook(idEmpleadoRegistrado);
                            break;
                    }

                    ListarEmpleados();
                    LimpiarCamposEmpleado();
                } else {
                    JOptionPane.showMessageDialog(null, "Error al registrar el empleado");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "El salario debe ser un número entero válido");
            }
        } else {
            JOptionPane.showMessageDialog(null, "Todos los campos son obligatorios");
        }
    }//GEN-LAST:event_btnIniciar1ActionPerformed

    private void btnRegistrarSalaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarSalaActionPerformed
        if (txtNombreSala.getText().isEmpty() || txtMesas.getText().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Los campos están vacíos");
        } else {
            sl.setName(txtNombreSala.getText());
            try {
                int cantidadMesas = Integer.parseInt(txtMesas.getText());

                if (cantidadMesas > 15) {
                    JOptionPane.showMessageDialog(null, "No se pueden agregar más de 15 mesas por sala.", "Validación", JOptionPane.WARNING_MESSAGE);
                    return; // Salir del método sin registrar la sala
                }

                sl.setN_tables(cantidadMesas); // Establecer la cantidad de mesas

                if (slDao.crear(sl)) {
                    // Recuperar el ID de la sala recién creada
                    Salas nuevaSala = slDao.obtenerPorNombre(sl.getName());
                    if (nuevaSala != null) {
                        MesasDao mesasDao = new MesasDao();
                        if (mesasDao.registrarMesas(cantidadMesas, nuevaSala.getId())) {
                            JOptionPane.showMessageDialog(null, "Sala y Mesas Registradas");
                            LimpiarSala();
                            ListarSalas();
                            panelSalas(); // Actualizar la lista de salas
                            jTabbedPane1.setSelectedIndex(0); // Volver a la pestaña de salas
                        } else {
                            JOptionPane.showMessageDialog(null, "Sala Registrada, pero error al registrar las mesas");
                        }
                    } else {
                        JOptionPane.showMessageDialog(null, "Error al obtener el ID de la sala");
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Error al registrar la sala");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "El número de mesas debe ser un valor entero");
            }
        }
    }//GEN-LAST:event_btnRegistrarSalaActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        if (txtComentario.getText().equals("")) {
            JOptionPane.showMessageDialog(null, "SELECCIONE UNA FILA");
        } else {
            int id = Integer.parseInt(tableMenu.getValueAt(tableMenu.getSelectedRow(), 0).toString());
            DefaultTableModel tmp = (DefaultTableModel) tableMenu.getModel();
            for (int i = 0; i < tableMenu.getRowCount(); i++) {
                if (tableMenu.getValueAt(i, 0).equals(id)) {
                    tmp.setValueAt(txtComentario.getText(), i, 5);
                    txtComentario.setText("");
                    tableMenu.clearSelection();
                    TotalPagar(tableMenu, TotalFinalizar);
                    return;
                }
            }
        }
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
        int filaSeleccionada = tableMenu.getSelectedRow(); // Asumo que tableMenu es la tabla del pedido

        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(null, "Seleccione un plato para modificar la cantidad.");
        } else {
            DefaultTableModel modeloPedido = (DefaultTableModel) tableMenu.getModel();
            int cantidadActual;
            try {
                cantidadActual = Integer.parseInt(modeloPedido.getValueAt(filaSeleccionada, 2).toString()); // Obtener la cantidad actual (columna 2)
                if (cantidadActual > 1) {
                    modeloPedido.setValueAt(cantidadActual - 1, filaSeleccionada, 2); // Decrementar la cantidad
                    // Recalcular el subtotal
                    double precioUnitario = Double.parseDouble(modeloPedido.getValueAt(filaSeleccionada, 3).toString()); // Obtener el precio unitario (columna 3)
                    double nuevoSubtotal = precioUnitario * (cantidadActual - 1);
                    modeloPedido.setValueAt(nuevoSubtotal, filaSeleccionada, 4); // Actualizar el subtotal (columna 4)
                    TotalPagar(tableMenu, totalMenu); // Recalcular el total a pagar
                } else {

                    int confirmacion = JOptionPane.showConfirmDialog(null, "¿Eliminar este producto del pedido?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
                    if (confirmacion == JOptionPane.YES_OPTION) {
                        modeloPedido.removeRow(filaSeleccionada);
                        TotalPagar(tableMenu, totalMenu); // Recalcular el total a pagar después de eliminar
                    }
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Error al obtener la cantidad o el precio del producto.");
                e.printStackTrace();
            }
        }
    }//GEN-LAST:event_jButton7ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        if (tableMenu.getRowCount() > 0) {
            try {
                int tableId = Integer.parseInt(txtTempNumMesa.getText());
                int roomId = Integer.parseInt(txtTempIdSala.getText());
                OrderDetailDao orderDetailDao = new OrderDetailDao();

                if (orderDetailDao.existenDetallesPedido(tableId, roomId)) {
                    orderDetailDao.eliminarDetallesPorMesaYSala(tableId, roomId);
                }

                for (int i = 0; i < tableMenu.getRowCount(); i++) {
                    int productId = Integer.parseInt(tableMenu.getValueAt(i, 0).toString());
                    String nombreProducto = tableMenu.getValueAt(i, 1).toString();
                    int quantity = Integer.parseInt(tableMenu.getValueAt(i, 2).toString());
                    BigDecimal price = new BigDecimal(tableMenu.getValueAt(i, 3).toString());
                    BigDecimal subtotal = new BigDecimal(tableMenu.getValueAt(i, 4).toString());

                    OrderDetail detalle = new OrderDetail();
                    detalle.setTableId(tableId);
                    detalle.setProductsId(productId);
                    detalle.setQuantity(quantity);
                    detalle.setPrices(price);
                    detalle.setSubtotal(subtotal);
                    detalle.setRoomId(roomId);
                    orderDetailDao.registrarDetalle(detalle);
                }

                LimpiarTablePedido();
                calcularTotalPagar();
                JOptionPane.showMessageDialog(null, "Pedido guardado para la mesa N°: " + tableId + " en la sala N°: " + roomId);
                cargarComboMeseros();
                cargarComboCajeros();
                cargarComboCajas();
                txtNumSalaFinalizar.setText(txtTempIdSala.getText());
                cargarDatosFinalizarPedido(tableId);
                int finalizarIndex = getIndexPestana("Finalizar");

                pedidoRealizado = true;
                jTabbedPane1.setEnabledAt(finalizarIndex, true);

                if (finalizarIndex != -1) {
                    jTabbedPane1.setSelectedIndex(finalizarIndex);
                } else {
                    JOptionPane.showMessageDialog(null, "Error: La pestaña 'Finalizar' no se encuentra.");
                }

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Error en el formato de los datos.");
                e.printStackTrace();
            }
        } else {
            JOptionPane.showMessageDialog(null, "NO HAY PRODUCTOS EN EL PEDIDO");
        }
    }

    private int getIndexPestana(String nombrePestana) {
        for (int i = 0; i < jTabbedPane1.getTabCount(); i++) {
            if (jTabbedPane1.getTitleAt(i).equals(nombrePestana)) {
                return i;
            }
        }
        return -1; // Si no se encuentra la pestaña
    }

    private void LimpiarTablePedido() {
        DefaultTableModel modelo = (DefaultTableModel) tableMenu.getModel();
        modelo.setRowCount(0);
    }

    private void calcularTotalPagar() {
        TotalPagar(tableMenu, totalMenu);
    }

    private Pedido RegistrarPedido() {
        Pedido pedido = new Pedido();
        PedidoDao pedidoDao = new PedidoDao();

        pedido.setCashId(obtenerCashId());
        pedido.setTableId(obtenerTableIdSeleccionada());
        pedido.setWaiterId(obtenerWaiterId());
        try {
            pedido.setTotal(new BigDecimal(totalMenu.getText()));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Error en el formato del total a pagar.");
            e.printStackTrace();
            return null;
        }
        pedido.setStatus(1);
        pedido.setCashRegisterId(obtenerCashRegisterId());

        int pedidoId = pedidoDao.registrarPedido(pedido);

        if (pedidoId > 0) {
            pedido.setId(pedidoId);
            return pedido;
        } else {
            return null;
        }
    }

    private void detallePedido(Pedido pedido) {

    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        DefaultTableModel tmp = (DefaultTableModel) tableMenu.getModel();

        if (tblTemPlatos.getSelectedRow() >= 0) {
            int idProducto = Integer.parseInt(tblTemPlatos.getValueAt(tblTemPlatos.getSelectedRow(), 0).toString());
            String descripcion = tblTemPlatos.getValueAt(tblTemPlatos.getSelectedRow(), 1).toString();
            double precio = Double.parseDouble(tblTemPlatos.getValueAt(tblTemPlatos.getSelectedRow(), 2).toString());
            double subtotalInicial = 1 * precio;

            boolean encontrado = false;

            for (int i = 0; i < tableMenu.getRowCount(); i++) {
                Object valueAt = tableMenu.getValueAt(i, 0);
                if (valueAt != null && valueAt.equals(idProducto)) {
                    encontrado = true;
                    try {
                        int cantidadActual = Integer.parseInt(tableMenu.getValueAt(i, 2).toString());
                        int nuevaCantidad = cantidadActual + 1;
                        double nuevoSubtotal = precio * nuevaCantidad;
                        tmp.setValueAt(nuevaCantidad, i, 2);
                        tmp.setValueAt(nuevoSubtotal, i, 4);
                        TotalPagar(tableMenu, totalMenu);
                        return;
                    } catch (NumberFormatException e) {
                        JOptionPane.showMessageDialog(null, "Error en el formato de cantidad o subtotal en el pedido.");
                        e.printStackTrace();
                        return;
                    }
                }
            }

            if (!encontrado) {
                Object[] nuevoItem = new Object[6];
                nuevoItem[0] = idProducto;
                nuevoItem[1] = descripcion;
                nuevoItem[2] = 1;         // Cantidad inicial
                nuevoItem[3] = precio;
                nuevoItem[4] = subtotalInicial;
                nuevoItem[5] = "";         // Comentarios
                tmp.addRow(nuevoItem);
                TotalPagar(tableMenu, totalMenu);
            }

        } else {
            JOptionPane.showMessageDialog(null, "SELECCIONA UNA FILA");
        }
    }//GEN-LAST:event_jButton4ActionPerformed

    private void btnFinalizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFinalizarActionPerformed
if (txtNumMesaFinalizar.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(null, "No se ha especificado el número de mesa para finalizar la orden.", "Advertencia", JOptionPane.WARNING_MESSAGE);
        return; // Detiene la ejecución del método si el campo está vacío
    }

    try {
        int tableId = Integer.parseInt(txtNumMesaFinalizar.getText());
        BigDecimal totalFinal = new BigDecimal(TotalFinalizar.getText().replace("$ ", ""));
        // Obtener los nombres del mesero, cajero y caja de los JComboBox
        String nombreMesero = MeseroFinalizar.getSelectedItem().toString();
        String nombreCajero = CajeroFinalizar.getSelectedItem().toString();
        String nombreCaja = Caja.getSelectedItem().toString();

        // Obtener el nombre de la sala del JComboBox
        String nombreSala = txtNumSalaFinalizar.getText().toString();
        // Obtener la hora y fecha actuales
        Time horaActual = new Time(System.currentTimeMillis());
        java.sql.Date fechaActual = new java.sql.Date(System.currentTimeMillis());

        // 2.1. Crear un objeto Order
        Order nuevaOrden = new Order();
        nuevaOrden.setTableId(tableId);
        nuevaOrden.setTotal(totalFinal);
        nuevaOrden.setWaiter(nombreMesero);
        nuevaOrden.setCashRegister(nombreCaja);
        nuevaOrden.setCash(nombreCajero);
        nuevaOrden.setHora(horaActual);
        nuevaOrden.setFecha(fechaActual);
        nuevaOrden.setRoom(nombreSala); // Establecer el nombre de la sala

        // 2.2. Registrar la orden en la tabla 'order' y obtener el ID generado
        OrderDao orderDao = new OrderDao();
        int orderId = orderDao.registrarOrden(nuevaOrden);

        if (orderId > 0) {
            JOptionPane.showMessageDialog(null, "Orden N°: " + orderId + " finalizada correctamente para la Mesa: " + tableId);

            // 2.3. Eliminar los order_details asociados a esta mesa
            OrderDetailDao orderDetailDao = new OrderDetailDao();
            boolean eliminacionExitosa = orderDetailDao.eliminarDetallesPorMesa(tableId);
            if (eliminacionExitosa) {
                //JOptionPane.showMessageDialog(null, "Detalles del pedido eliminados.");
                DefaultTableModel modeloFinalizar = (DefaultTableModel) jTable7.getModel();
                modeloFinalizar.setRowCount(0);
                TotalFinalizar.setText("$ 0.00");
                txtNumMesaFinalizar.setText("");
                jTabbedPane1.setSelectedIndex(0);
                cargarHistorialPedidos(); // Llamar aquí para actualizar la tabla de historial
            } else {
                //JOptionPane.showMessageDialog(null, "Error al eliminar los detalles del pedido.");
            }
        } else {
            JOptionPane.showMessageDialog(null, "Error al finalizar la orden.");
        }

    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(null, "Error en el formato del número de mesa.");
        e.printStackTrace();
    } catch (NullPointerException e) {
        JOptionPane.showMessageDialog(null, "Error: Asegúrese de que todos los campos estén llenos.");
        e.printStackTrace();
    }
    }//GEN-LAST:event_btnFinalizarActionPerformed

    private void txtTelefonoConfigActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTelefonoConfigActionPerformed

    }//GEN-LAST:event_txtTelefonoConfigActionPerformed

    private void txtTelefonoConfigKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTelefonoConfigKeyTyped
        char c = evt.getKeyChar();
        if (!(Character.isDigit(c) || (c == java.awt.event.KeyEvent.VK_BACK_SPACE) || (c == java.awt.event.KeyEvent.VK_DELETE)) || txtTelefonoConfig.getText().length() >= 10) {
            evt.consume();
        }
    }//GEN-LAST:event_txtTelefonoConfigKeyTyped

    private void btnActualizarSalaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarSalaActionPerformed
        if (txtIdSala.getText().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Seleccione una sala de la tabla para actualizar");
        } else if (txtNombreSala.getText().isEmpty() || txtMesas.getText().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Los campos de Nombre y Mesas no pueden estar vacíos");
        } else {
            sl.setId(Integer.parseInt(txtIdSala.getText())); // Establecer el ID de la sala a actualizar
            sl.setName(txtNombreSala.getText());
            try {
                int cantidadMesas = Integer.parseInt(txtMesas.getText());

                // Validación para no permitir más de 15 mesas
                if (cantidadMesas > 15) {
                    JOptionPane.showMessageDialog(null, "No se pueden agregar más de 15 mesas por sala.", "Validación", JOptionPane.WARNING_MESSAGE);
                    return; // Salir del método sin actualizar la sala
                }

                sl.setN_tables(cantidadMesas); // Actualizar la cantidad de mesas

                if (slDao.actualizar(sl)) { //método "actualizar" del SalasDao

                    JOptionPane.showMessageDialog(null, "Sala Actualizada");
                    LimpiarSala();
                    ListarSalas(); // Refrescar la tabla
                    panelSalas(); // Volver a cargar los botones de las salas
                    jTabbedPane1.setSelectedIndex(0); // Volver a la pestaña de salas
                } else {
                    JOptionPane.showMessageDialog(null, "Error al actualizar la sala");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "El número de mesas debe ser un valor entero");
            }
        }
    }//GEN-LAST:event_btnActualizarSalaActionPerformed

    private void btnEliminarSalaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarSalaActionPerformed
        if (txtIdSala.getText().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Seleccione una sala de la tabla para eliminar");
        } else {
            int confirmacion = JOptionPane.showConfirmDialog(null, "¿Está seguro de eliminar esta sala y todas sus mesas?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
            if (confirmacion == JOptionPane.YES_OPTION) {
                int idSala = Integer.parseInt(txtIdSala.getText());
                MesasDao mesasDao = new MesasDao();

                // 1. Intenta eliminar las mesas asociadas
                if (mesasDao.eliminarMesasPorSala(idSala)) {
                    // 2. Si la eliminación de mesas fue exitosa (o no hubo mesas), intenta eliminar la sala
                    if (slDao.eliminar(idSala)) {
                        JOptionPane.showMessageDialog(null, "Sala y sus mesas eliminadas");
                        LimpiarSala();
                        ListarSalas();
                        panelSalas();
                        jTabbedPane1.setSelectedIndex(0);
                    } else {
                        JOptionPane.showMessageDialog(null, "Error al eliminar la sala (después de intentar eliminar mesas)");
                        // *Aquí es donde probablemente está ocurriendo tu error para "Dano"*
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Error al eliminar las mesas de la sala");
                }
            }
        }
    }//GEN-LAST:event_btnEliminarSalaActionPerformed

    private void btnNuevoSalaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoSalaActionPerformed
        LimpiarSala();
    }//GEN-LAST:event_btnNuevoSalaActionPerformed

    private void BtnsalasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnsalasActionPerformed
        int salasIndex = getTabIndex("Salas"); // Obtener el índice de la pestaña "Salas"
        if (salasIndex != -1 && jTabbedPane1.isEnabledAt(salasIndex)) {
            jTabbedPane1.setSelectedIndex(salasIndex);
            LimpiarSala();
            ListarSalas();
            panelSalas();
        } else {
            JOptionPane.showMessageDialog(this, "No tienes permiso para acceder a la sección de Salas.", "Acceso Denegado", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_BtnsalasActionPerformed

    private void CajeroFinalizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CajeroFinalizarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_CajeroFinalizarActionPerformed

    private void ActuzalizarPrecioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ActuzalizarPrecioActionPerformed
        TotalPagar(tableMenu, totalMenu);
    }//GEN-LAST:event_ActuzalizarPrecioActionPerformed

    private void btnEliminarEmplActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarEmplActionPerformed
        int filaSeleccionada = TableUsuarios1.getSelectedRow();

        if (filaSeleccionada >= 0) {
            // Obtener el ID del empleado de la fila seleccionada
            int idEmpleadoAEliminar = Integer.parseInt(TableUsuarios1.getValueAt(filaSeleccionada, 0).toString());

            // Verificar si el ID del empleado a eliminar es el ID del admin 
            if (idEmpleadoAEliminar == 1) {
                JOptionPane.showMessageDialog(null, "El usuario 'admin' no puede ser eliminado.", "Acción no permitida", JOptionPane.WARNING_MESSAGE);
                return; // Detener el proceso de eliminación
            }

            // Mostrar un cuadro de diálogo de confirmación antes de eliminar
            int opcion = JOptionPane.showConfirmDialog(null, "¿Está seguro de que desea eliminar a este empleado?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);

            if (opcion == JOptionPane.YES_OPTION) {
                EmpleadoDao empleadoDao = new EmpleadoDao();

                // Obtener el rol del empleado antes de eliminarlo (necesitas un método en EmpleadoDao para esto)
                String rolEmpleado = empleadoDao.obtenerRolEmpleadoPorId(idEmpleadoAEliminar);

                // Llamar al método para eliminar el empleado de la tabla principal
                if (empleadoDao.Eliminar(idEmpleadoAEliminar)) {
                    // Eliminar también de la tabla de rol correspondiente
                    switch (rolEmpleado.toLowerCase()) {
                        case "mesero":
                            WaitersDao waitersDao = new WaitersDao();
                            waitersDao.EliminarWaiter(idEmpleadoAEliminar); // Necesitas este método en WaitersDao
                            break;
                        case "cajero":
                            CashierDao cashierDao = new CashierDao();
                            cashierDao.EliminarCashier(idEmpleadoAEliminar); // Necesitas este método en CashierDao
                            break;
                        case "cocinero":
                            CookDao cookDao = new CookDao();
                            cookDao.EliminarCook(idEmpleadoAEliminar); // Necesitas este método en CookDao
                            break;
                    }

                    JOptionPane.showMessageDialog(null, "Empleado eliminado correctamente");
                    ListarEmpleados(); // Actualizar la tabla después de la eliminación
                    LimpiarCamposEmpleado(); // Limpiar los campos del formulario
                } else {
                    JOptionPane.showMessageDialog(null, "Error al eliminar el empleado");
                }
            }
        } else {
            JOptionPane.showMessageDialog(null, "Por favor, seleccione un empleado de la tabla para eliminar.");
        }
    }//GEN-LAST:event_btnEliminarEmplActionPerformed

    private void NomEmpleadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_NomEmpleadoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_NomEmpleadoActionPerformed

    private void btnEditarEmplActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarEmplActionPerformed
        if (txtIdEmpleadoEditar.getText().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Seleccione un empleado para editar en la tabla.");
            return;
        }

        if (!NomEmpleado.getText().isEmpty() && !SalarioEmpleado.getText().isEmpty() && RolEmpleado.getSelectedItem() != null && HorarioEntradaH.getSelectedItem() != null && HorarioEntradaM.getSelectedItem() != null && HorarioSalidaH.getSelectedItem() != null && HorarioSalidaM.getSelectedItem() != null) {
            String nombreEmpleado = NomEmpleado.getText().trim();
            String nuevoRolEmpleado = RolEmpleado.getSelectedItem().toString();
            String horaEntrada = (String) HorarioEntradaH.getSelectedItem();
            String minutoEntrada = (String) HorarioEntradaM.getSelectedItem();
            String horaSalida = (String) HorarioSalidaH.getSelectedItem();
            String minutoSalida = (String) HorarioSalidaM.getSelectedItem();
            String idEmpleadoStr = txtIdEmpleadoEditar.getText().trim();

            // Formatear las cadenas de horario
            String horarioEntrada = horaEntrada + ":" + minutoEntrada + ":00";
            String horarioSalida = horaSalida + ":" + minutoSalida + ":00";

            // Validaciones
            if (!nombreEmpleado.matches("^[a-zA-Z\\s]+$")) {
                JOptionPane.showMessageDialog(null, "El nombre del empleado solo puede contener letras y espacios.", "Error de formato", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!horarioEntrada.matches("^([01]\\d|2[0-3]):([0-5]\\d):([0-5]\\d)$")) {
                JOptionPane.showMessageDialog(null, "Formato de hora de entrada inválido. Debe ser HH:mm:ss");
                return;
            }

            if (!horarioSalida.matches("^([01]\\d|2[0-3]):([0-5]\\d):([0-5]\\d)$")) {
                JOptionPane.showMessageDialog(null, "Formato de hora de salida inválido. Debe ser HH:mm:ss");
                return;
            }

            try {
                PrecioDocumentFilter salarioFilter = (PrecioDocumentFilter) ((javax.swing.text.AbstractDocument) SalarioEmpleado.getDocument()).getDocumentFilter();
                double salarioEmpleadoDouble = salarioFilter.getPrecioValue();
                int salarioEmpleado = (int) salarioEmpleadoDouble;
                int idEmpleado = Integer.parseInt(idEmpleadoStr);

                        Empleado empleado = new Empleado();
                empleado.setId(idEmpleado);
                empleado.setNombre(nombreEmpleado);
                empleado.setSalario(salarioEmpleado);
                empleado.setRol(nuevoRolEmpleado);
                empleado.setHorarioEntrada(horarioEntrada);
                empleado.setHorarioSalida(horarioSalida);

                EmpleadoDao empleadoDao = new EmpleadoDao();

                // Obtener el rol actual del empleado antes de la modificación
                String antiguoRolEmpleado = empleadoDao.obtenerRolEmpleadoPorId(idEmpleado);

                if (empleadoDao.modificarEmpleado(empleado)) {
                    // Actualizar también en la tabla de rol correspondiente si el rol ha cambiado
                    if (!antiguoRolEmpleado.equalsIgnoreCase(nuevoRolEmpleado)) {
                        // Eliminar de la tabla del rol antiguo
                        switch (antiguoRolEmpleado.toLowerCase()) {
                            case "mesero":
                                WaitersDao waitersDao = new WaitersDao();
                                waitersDao.EliminarWaiter(idEmpleado);
                                break;
                            case "cajero":
                                CashierDao cashierDao = new CashierDao();
                                cashierDao.EliminarCashier(idEmpleado);
                                break;
                            case "cocinero":
                                CookDao cookDao = new CookDao();
                                cookDao.EliminarCook(idEmpleado);
                                break;
                        }

                        // Insertar en la tabla del nuevo rol
                        switch (nuevoRolEmpleado.toLowerCase()) {
                            case "mesero":
                                WaitersDao waitersDao = new WaitersDao();
                                waitersDao.RegistrarWaiter(idEmpleado);
                                break;
                            case "cajero":
                                CashierDao cashierDao = new CashierDao();
                                cashierDao.RegistrarCashier(idEmpleado);
                                break;
                            case "cocinero":
                                CookDao cookDao = new CookDao();
                                cookDao.RegistrarCook(idEmpleado);
                                break;
                        }
                    }

                    JOptionPane.showMessageDialog(null, "Empleado Modificado");
                    int filaSeleccionada = TableUsuarios1.getSelectedRow(); // Obtener la fila seleccionada ANTES de refrescar
                    ListarEmpleados(); // Refresca la tabla
                    if (filaSeleccionada != -1 && TableUsuarios1.getRowCount() > filaSeleccionada) {
                        TableUsuarios1.setRowSelectionInterval(filaSeleccionada, filaSeleccionada); // Intenta seleccionar la misma fila
                    }
                    LimpiarCamposEmpleado();

                } else {
                    JOptionPane.showMessageDialog(null, "Error al modificar el empleado");
                }

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "El salario debe ser un número entero válido");
            }

        } else {
            JOptionPane.showMessageDialog(null, "Todos los campos son obligatorios");
        }
    }//GEN-LAST:event_btnEditarEmplActionPerformed

    private void btnLimpiarEmplActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarEmplActionPerformed
        LimpiarCamposEmpleado();
    }//GEN-LAST:event_btnLimpiarEmplActionPerformed

    private void btnPedidosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPedidosActionPerformed
        int ordenIndex = getTabIndex("Historial de pedidos"); // Obtener el índice de la pestaña "Orden" (asumiendo este título)
        if (ordenIndex != -1 && jTabbedPane1.isEnabledAt(ordenIndex)) {
            jTabbedPane1.setSelectedIndex(ordenIndex);
        } else {
            JOptionPane.showMessageDialog(this, "No tienes permiso para acceder a la sección de Pedidos.", "Acceso Denegado", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnPedidosActionPerformed

    private void privHisPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_privHisPActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_privHisPActionPerformed

    private void btnElimUser1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnElimUser1ActionPerformed
        int filaSeleccionada = TableUsuarios.getSelectedRow();

        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Por favor, selecciona una fila para eliminar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return; // No se seleccionó ninguna fila
        }

        // Verificar si la fila seleccionada es la primera fila (índice 0)
        if (filaSeleccionada == 0) {
            JOptionPane.showMessageDialog(this, "No se puede eliminar el usuario Administrador.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return; // No permitir eliminar la primera fila
        }

        // Obtener el ID del usuario a eliminar
        int idUsuarioAEliminar = (int) TableUsuarios.getValueAt(filaSeleccionada, 0);

        int opcion = JOptionPane.showConfirmDialog(this, "¿Está seguro de que desea eliminar este usuario?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);

        if (opcion == JOptionPane.YES_OPTION) {
            UsuarioDao usuarioDao = new UsuarioDao();
            if (usuarioDao.EliminarUsuario(idUsuarioAEliminar)) {
                JOptionPane.showMessageDialog(this, "Usuario eliminado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                // Actualizar la tabla después de la eliminación
                cargarUsuariosEnTabla();
            } else {
                JOptionPane.showMessageDialog(this, "Error al eliminar el usuario.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnElimUser1ActionPerformed

    private void btnEditUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditUserActionPerformed
        int filaSeleccionada = TableUsuarios.getSelectedRow();

        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Por favor, selecciona un usuario para editar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return; // No se seleccionó ninguna fila
        }

        // Verificar nuevamente que no sea el administrador (por si acaso)
        if (filaSeleccionada == 0) {
            JOptionPane.showMessageDialog(this, "El usuario administrador no puede ser editado.", "Acción no permitida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Obtener el ID del usuario a editar (asumiendo que el ID está en la primera columna)
        int idUsuarioAEditar = (int) TableUsuarios.getValueAt(filaSeleccionada, 0);

        String nombreEmpleadoSeleccionado = EmpleadosUser.getSelectedItem().toString();
        String nuevoNombreUsuario = txtNombre.getText();
        String nuevaContraseña = txtContraseña.getText();

        EmpleadoDao empleadoDao = new EmpleadoDao();
        int nuevoEmpleadoId = empleadoDao.obtenerIdEmpleadoPorNombre(nombreEmpleadoSeleccionado);

        if (nuevoEmpleadoId != -1) {
            UsuarioDao usuarioDao = new UsuarioDao();

            // Verificar si el nuevo nombre de usuario ya existe para otro usuario
            // Excluimos al usuario que se está editando
            if (usuarioDao.existeUsuarioConNombreUsuario(nuevoNombreUsuario)
                    && !nuevoNombreUsuario.equals((String) TableUsuarios.getValueAt(filaSeleccionada, 2))) {
                JOptionPane.showMessageDialog(this, "El nombre de usuario ya existe. Por favor, elige otro.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Crear un objeto Usuario con los datos actualizados
            Usuario usuarioActualizado = new Usuario();
            usuarioActualizado.setId(idUsuarioAEditar);
            usuarioActualizado.setEmpleadoId(nuevoEmpleadoId);
            usuarioActualizado.setNombreUsuario(nuevoNombreUsuario);
            usuarioActualizado.setPassword(nuevaContraseña);

            // Actualizar el usuario en la base de datos
            if (usuarioDao.ModificarUsuario(usuarioActualizado)) {
                JOptionPane.showMessageDialog(this, "Usuario actualizado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                // Actualizar la tabla
                cargarUsuariosEnTabla();
                // Limpiar los campos y deshabilitar el botón de editar
                limpiarCamposNuevoUsuario();
                btnEditUser.setEnabled(false);
                TableUsuarios.clearSelection(); // Deseleccionar la fila
            } else {
                JOptionPane.showMessageDialog(this, "Error al actualizar el usuario.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo obtener el ID del empleado seleccionado.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnEditUserActionPerformed

    private void btnLimUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimUserActionPerformed
        // Limpiar el JTextField txtNombre
        txtNombre.setText("");

        // Limpiar el JTextField txtContraseña
        txtContraseña.setText("");

        // Resetear el JComboBox EmpleadosUser a la primera opción (o deseleccionar)
        EmpleadosUser.setSelectedIndex(0); // Asumiendo que la primera opción es un valor por defecto o un "Seleccionar"

        btnEditUser.setEnabled(false);

        TableUsuarios.clearSelection();
    }//GEN-LAST:event_btnLimUserActionPerformed

    private void EmpleadosUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_EmpleadosUserActionPerformed

    }//GEN-LAST:event_EmpleadosUserActionPerformed

    private void btnGuardarPrivActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarPrivActionPerformed
        boolean alMenosUnoSeleccionado = false;

        if (privOrd.isSelected() || privHisP.isSelected() || privDatEmp.isSelected()
                || privConfSal.isSelected() || privEditProd.isSelected() /* || ... otros checkboxes ... */) {
            alMenosUnoSeleccionado = true;
        }

        if (alMenosUnoSeleccionado) {
            String nombreRolSeleccionado = (String) cbxRol.getSelectedItem(); // Obtener el nombre del rol del JComboBox

            RolDao rolDao = new RolDao();
            Rol rol = rolDao.obtenerRolPorNombre(nombreRolSeleccionado);

            if (rol != null) {
                int roleId = rol.getId();

                // Eliminar los privilegios existentes para este rol
                rolDao.eliminarPrivilegiosPorRolId(roleId);

                // Crear un objeto Privilegio
                Privilegio privilegio = new Privilegio();
                privilegio.setRoleId(roleId);
                privilegio.setOrden(privOrd.isSelected());
                privilegio.setHistorialPedidos(privHisP.isSelected());
                privilegio.setModificacionDatosEmpresa(privDatEmp.isSelected());
                privilegio.setConfiguracionSalasMesas(privConfSal.isSelected());
                privilegio.setEdicionProductos(privEditProd.isSelected());

                // Guardar los nuevos privilegios
                rolDao.guardarPrivilegiosPorRol(privilegio);

                JOptionPane.showMessageDialog(this, "Privilegios guardados para el rol: " + nombreRolSeleccionado, "Éxito", JOptionPane.INFORMATION_MESSAGE);

            } else {
                JOptionPane.showMessageDialog(this, "Error al obtener la información del rol seleccionado.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            // Mostrar un mensaje al usuario indicando que debe seleccionar al menos un privilegio
            JOptionPane.showMessageDialog(this, "Debes seleccionar al menos un privilegio para guardar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnGuardarPrivActionPerformed

    private void txtNombreSalaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNombreSalaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNombreSalaActionPerformed

    private void txtNombreSalaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNombreSalaKeyTyped
        char c = evt.getKeyChar();
        boolean mayuscula = Character.isUpperCase(c);
        boolean digito = Character.isDigit(c);

        if (!mayuscula && !digito) {
            evt.consume(); // Evita que se ingrese el carácter si no es mayúscula o número
        } else if (txtNombreSala.getText().length() >= 10) {
            evt.consume(); // Evita que se ingrese el carácter si se alcanza la longitud máxima
        }
    }//GEN-LAST:event_txtNombreSalaKeyTyped

    private void txtMesasKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMesasKeyTyped
        char c = evt.getKeyChar();
        boolean digito = Character.isDigit(c);
        boolean backspace = (c == '\b'); // Permite la tecla de retroceso

        if (!digito && !backspace) {
            evt.consume();

        }
    }//GEN-LAST:event_txtMesasKeyTyped

    private void txtComentarioKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtComentarioKeyTyped
        if (txtComentario.getText().length() >= 50) {
            evt.consume(); // Evita que se ingrese el carácter si se alcanza la longitud máxima

        }
    }//GEN-LAST:event_txtComentarioKeyTyped

    private void txtNomEmpresaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNomEmpresaKeyTyped
        if (txtNomEmpresa.getText().length() >= 30) {
            evt.consume(); // Evita que se ingrese el carácter si se alcanza la longitud máxima

        }
    }//GEN-LAST:event_txtNomEmpresaKeyTyped

    private void txtDireccionConfigKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDireccionConfigKeyTyped
        if (txtDireccionConfig.getText().length() >= 40) {
            evt.consume(); // Evita que se ingrese el carácter si se alcanza la longitud máxima
        }
    }//GEN-LAST:event_txtDireccionConfigKeyTyped

    private void NomEmpleadoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NomEmpleadoKeyTyped
        char c = evt.getKeyChar();
        boolean mayuscula = Character.isUpperCase(c) || (c == 'Ñ'); // Verifica si es mayúscula o 'Ñ'
        boolean espacio = Character.isWhitespace(c); // Verifica si es un espacio en blanco
        boolean backspace = (c == '\b'); // Permite la tecla de retroceso
        boolean enieMinuscula = (c == 'ñ'); // Permite la 'ñ' minúscula

        if (!mayuscula && !espacio && !backspace && !enieMinuscula) {
            evt.consume(); // Evita que se ingrese el carácter si no es mayúscula, 'Ñ', espacio, backspace o 'ñ'
        } else if (NomEmpleado.getText().length() >= 50) {
            evt.consume(); // Evita que se ingrese el carácter si se alcanza la longitud máxima
        }
    }//GEN-LAST:event_NomEmpleadoKeyTyped

    private void SalarioEmpleadoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SalarioEmpleadoKeyTyped
        char c = evt.getKeyChar();
        boolean digito = Character.isDigit(c);
        boolean backspace = (c == '\b'); // Permite la tecla de retroceso

        if (!digito && !backspace) {
            evt.consume(); // Evita que se ingrese el carácter si no es un dígito o backspace
        }
    }//GEN-LAST:event_SalarioEmpleadoKeyTyped

    private void cerrarSesionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cerrarSesionActionPerformed
        // 1. Limpiar la información del usuario actual (si la tienes almacenada)
        this.usuarioLogueado = null;

        // 2. Cerrar la ventana actual (la ventana principal de la aplicación)
        this.dispose(); // Cierra la ventana actual

        // 3. Volver a la pantalla de inicio de sesión
        Login loginForm = new Login(); // Crea una instancia de tu formulario de inicio de sesión
        loginForm.setVisible(true); // Muestra el formulario de inicio de sesión
        loginForm.setLocationRelativeTo(null); // Centra el formulario de inicio de sesión (opcional)

    }//GEN-LAST:event_cerrarSesionActionPerformed

    private void txtNombrePlatoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNombrePlatoKeyTyped
        char c = evt.getKeyChar();

        // Convertir a mayúscula automáticamente (incluyendo 'ñ' a 'Ñ')
        if (Character.isLowerCase(c) && c != 'ñ') {
            evt.setKeyChar(Character.toUpperCase(c));
        } else if (c == 'ñ') {
            evt.setKeyChar('Ñ'); // Convertir 'ñ' a 'Ñ'
        }

        // Permitir solo letras mayúsculas, 'Ñ' y espacios
        if (!Character.isUpperCase(c) && c != 'Ñ' && !Character.isWhitespace(c)) {
            evt.consume(); // Consume el evento si no es mayúscula, 'Ñ' ni espacio
        }

        // Limitar la longitud máxima a 15 caracteres
        if (txtNombrePlato.getText().length() >= 15) {
            evt.consume(); // Consume el evento si se alcanza la longitud máxima
        }
    }//GEN-LAST:event_txtNombrePlatoKeyTyped

    private void NomEmpleadoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_NomEmpleadoKeyReleased
        // TODO add your handling code here:
    }//GEN-LAST:event_NomEmpleadoKeyReleased

    private int getTabIndex(String title) {
        for (int i = 0; i < jTabbedPane1.getTabCount(); i++) {
            if (jTabbedPane1.getTitleAt(i).equals(title)) {
                return i;
            }
        }
        return -1; // Si no se encuentra la pestaña
    }

    private String obtenerIdMeseroSeleccionado() {
        return MeseroFinalizar.getSelectedItem().toString();
    }

    private String obtenerIdCajeroSeleccionado() {
        return CajeroFinalizar.getSelectedItem().toString();
    }

    private int obtenerIdCajaSeleccionada() {
        return Integer.parseInt(Caja.getSelectedItem().toString());
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Sistema.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Sistema.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Sistema.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Sistema.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {

            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton ActuzalizarPrecio;
    private javax.swing.JButton Btnsalas;
    private javax.swing.JComboBox<String> Caja;
    private javax.swing.JComboBox<String> CajeroFinalizar;
    private javax.swing.JComboBox<String> EmpleadosUser;
    private javax.swing.JPanel Finalizar;
    private javax.swing.JComboBox<String> HorarioEntradaH;
    private javax.swing.JComboBox<String> HorarioEntradaM;
    private javax.swing.JComboBox<String> HorarioSalidaH;
    private javax.swing.JComboBox<String> HorarioSalidaM;
    private javax.swing.JLabel LabelVendedor;
    private javax.swing.JComboBox<String> MeseroFinalizar;
    private javax.swing.JTextField NomEmpleado;
    private javax.swing.JPanel PanelDatosEmp;
    private javax.swing.JPanel PanelEmpleados;
    private javax.swing.JPanel PanelHIstorialPed;
    private javax.swing.JPanel PanelMesas;
    private javax.swing.JPanel PanelProductos;
    private javax.swing.JPanel PanelSalas;
    private javax.swing.JPanel PanelUsuarios;
    private javax.swing.JComboBox<String> RolEmpleado;
    private javax.swing.JLabel SalaNumero;
    private javax.swing.JTextField SalarioEmpleado;
    private javax.swing.JPanel Salas;
    private javax.swing.JTable TablePedidos;
    private javax.swing.JTable TableProductos;
    public javax.swing.JTable TableUsuarios;
    public javax.swing.JTable TableUsuarios1;
    private javax.swing.JLabel TotalFinalizar;
    private javax.swing.JButton btnActualizarConfig;
    private javax.swing.JButton btnActualizarSala;
    private javax.swing.JButton btnConfig;
    private javax.swing.JButton btnEditUser;
    private javax.swing.JButton btnEditarEmpl;
    private javax.swing.JButton btnEditarPlato;
    private javax.swing.JButton btnElimUser1;
    private javax.swing.JButton btnEliminarEmpl;
    private javax.swing.JButton btnEliminarPlato;
    private javax.swing.JButton btnEliminarSala;
    private javax.swing.JButton btnFinalizar;
    private javax.swing.JButton btnGuardarPlato;
    private javax.swing.JButton btnGuardarPriv;
    private javax.swing.JButton btnIniciar1;
    private javax.swing.JButton btnLimUser;
    private javax.swing.JButton btnLimpiarEmpl;
    private javax.swing.JButton btnNuevoPlato;
    private javax.swing.JButton btnNuevoSala;
    private javax.swing.JButton btnPedidos;
    private javax.swing.JButton btnProductos;
    private javax.swing.JButton btnRegUser;
    private javax.swing.JButton btnRegistrarSala;
    private javax.swing.JButton btnUsuarios;
    private javax.swing.JComboBox<String> cbxRol;
    private javax.swing.JButton cerrarSesion;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel41;
    private javax.swing.JLabel jLabel42;
    private javax.swing.JLabel jLabel43;
    private javax.swing.JLabel jLabel44;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel21;
    private javax.swing.JPanel jPanel22;
    private javax.swing.JPanel jPanel24;
    private javax.swing.JPanel jPanel25;
    private javax.swing.JPanel jPanel26;
    private javax.swing.JPanel jPanel27;
    private javax.swing.JPanel jPanel28;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel31;
    private javax.swing.JPanel jPanel33;
    private javax.swing.JPanel jPanel39;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel41;
    private javax.swing.JPanel jPanel42;
    private javax.swing.JPanel jPanel44;
    private javax.swing.JPanel jPanel45;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane10;
    private javax.swing.JScrollPane jScrollPane11;
    private javax.swing.JScrollPane jScrollPane12;
    private javax.swing.JScrollPane jScrollPane13;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JScrollPane jScrollPane8;
    private javax.swing.JScrollPane jScrollPane9;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTable jTable7;
    private javax.swing.JLabel labelLogo;
    private javax.swing.JLabel lblHoraActual;
    private javax.swing.JCheckBox privConfSal;
    private javax.swing.JCheckBox privDatEmp;
    private javax.swing.JCheckBox privEditProd;
    private javax.swing.JCheckBox privHisP;
    private javax.swing.JCheckBox privOrd;
    private javax.swing.JTable tableMenu;
    private javax.swing.JTable tblSalas;
    private javax.swing.JTable tblTemPlatos;
    private javax.swing.JLabel totalMenu;
    private javax.swing.JTextField txtBuscarProducto;
    private javax.swing.JTextPane txtComentario;
    private javax.swing.JTextField txtContraseña;
    private javax.swing.JTextField txtDireccionConfig;
    private javax.swing.JComboBox<String> txtHorarioEntradaH;
    private javax.swing.JComboBox<String> txtHorarioEntradaM;
    private javax.swing.JComboBox<String> txtHorarioSalidaH;
    private javax.swing.JComboBox<String> txtHorarioSalidaM;
    private javax.swing.JTextField txtIdEmpleadoEditar;
    private javax.swing.JTextField txtIdPlato;
    private javax.swing.JTextField txtIdSala;
    private javax.swing.JTextField txtMesas;
    private javax.swing.JTextField txtNomEmpresa;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtNombrePlato;
    private javax.swing.JTextField txtNombreSala;
    private javax.swing.JTextField txtNumMesaFinalizar;
    private javax.swing.JTextField txtNumSalaFinalizar;
    private javax.swing.JTextField txtPrecioPlato;
    private javax.swing.JTextField txtTelefonoConfig;
    private javax.swing.JTextField txtTempIdSala;
    private javax.swing.JTextField txtTempNumMesa;
    // End of variables declaration//GEN-END:variables

    public void LimpiarTable() {
        for (int i = 0; i < modelo.getRowCount(); i++) {
            modelo.removeRow(i);
            i = i - 1;
        }
    }

    private void cargarPrivilegiosDelUsuario() {
    // 1. Obtener el nombre del empleado del LabelVendedor
    String nombreEmpleadoLogueado = LabelVendedor.getText();

    // 2. Obtener el role_id usando el nuevo método en UsuarioDao
    int roleIdUsuario = usuarioDao.obtenerRoleIdPorNombreEmpleado(nombreEmpleadoLogueado);

    if (roleIdUsuario != -1) {
        // 3. Obtener los privilegios del rol
        privilegiosUsuario = rolDao.obtenerPrivilegiosPorRolId(roleIdUsuario);

        // === ¡AGREGA ESTAS LÍNEAS AQUÍ! ===
        if (privilegiosUsuario != null) {
            System.out.println("DEBUG - privilegiosUsuario POST-CARGA en cargarPrivilegiosDelUsuario():");
            System.out.println("DEBUG - isOrden(): " + privilegiosUsuario.isOrden());
            System.out.println("DEBUG - isHistorialPedidos(): " + privilegiosUsuario.isHistorialPedidos());
            System.out.println("DEBUG - isModificacionDatosEmpresa(): " + privilegiosUsuario.isModificacionDatosEmpresa());
            System.out.println("DEBUG - isConfiguracionSalasMesas(): " + privilegiosUsuario.isConfiguracionSalasMesas()); // ¡Este es el que nos importa!
            System.out.println("DEBUG - isEdicionProductos(): " + privilegiosUsuario.isEdicionProductos());
            System.out.println("DEBUG - isHabilitarUsuarios(): " + privilegiosUsuario.isHabilitarUsuarios());
            System.out.println("DEBUG - isEmployeeEdition(): " + privilegiosUsuario.isEmployeeEdition());
        }
        // ===================================

    } else {
        JOptionPane.showMessageDialog(this, "Error al obtener el rol del usuario.", "Error", JOptionPane.ERROR_MESSAGE);
    }
    }

private void aplicarPrivilegios() {
    System.out.println("Iniciando aplicarPrivilegios()");

    // Primero, deshabilitar todas las pestañas que se controlan por privilegios
    // Esto asegura un estado limpio antes de aplicar los permisos.
    for (int i = 0; i < jTabbedPane1.getTabCount(); i++) {
        String tabTitle = jTabbedPane1.getTitleAt(i);
        System.out.println("Pestaña: " + tabTitle + ", habilitada inicialmente: " + jTabbedPane1.isEnabledAt(i));
        if (tabTitle.equals("Salas") || tabTitle.equals("Historial de pedidos")
                || tabTitle.equals("Productos") || tabTitle.equals("Empleados")
                || tabTitle.equals("Configuracion Salas") || tabTitle.equals("Datos de la empresa")
                || tabTitle.equals("Usuarios")) {
            jTabbedPane1.setEnabledAt(i, false); // Inicia todas estas como deshabilitadas
            System.out.println("Pestaña: " + tabTitle + " DESHABILITADA");
        }
    }

    if (privilegiosUsuario != null) {
        System.out.println("privilegiosUsuario NO es nulo");

        // Habilitar pestaña "Salas" usando el privilegio 'isOrden()'
int salasIndex = getTabIndex("Salas");
System.out.println("Índice de la pestaña Salas: " + salasIndex); // ¿Qué índice devuelve?
if (salasIndex != -1) {
    boolean privilegioSalas = privilegiosUsuario.isOrden(); // El valor REAL de isOrden() para Mesero es true
    System.out.println("Privilegio de Salas (isOrden): " + privilegioSalas);
    jTabbedPane1.setEnabledAt(salasIndex, privilegioSalas); // Esto debería ser true
    System.out.println("Pestaña Salas habilitada: " + jTabbedPane1.isEnabledAt(salasIndex)); // ¿Es true o false?
}

        // Habilitar pestaña "Historial de pedidos"
        int historialIndex = getTabIndex("Historial de pedidos");
        if (historialIndex != -1) {
            boolean privilegioHistorial = privilegiosUsuario.isHistorialPedidos();
            System.out.println("Privilegio Historial: " + privilegioHistorial);
            jTabbedPane1.setEnabledAt(historialIndex, privilegioHistorial);
            System.out.println("Pestaña Historial habilitada: " + jTabbedPane1.isEnabledAt(historialIndex));
        }

        // Habilitar pestaña "Productos"
        int productosIndex = getTabIndex("Productos");
        if (productosIndex != -1) {
            boolean privilegioProductos = privilegiosUsuario.isEdicionProductos();
            System.out.println("Privilegio Productos: " + privilegioProductos);
            jTabbedPane1.setEnabledAt(productosIndex, privilegioProductos);
            System.out.println("Pestaña Productos habilitada: " + jTabbedPane1.isEnabledAt(productosIndex));
        }

        // Habilitar pestaña "Configuracion Salas" (usando isConfiguracionSalasMesas)
int configuracionSalasIndex = getTabIndex("Configuracion Salas");
System.out.println("Índice de la pestaña Configuracion Salas: " + configuracionSalasIndex); // ¿Qué índice devuelve?
if (configuracionSalasIndex != -1) {
    boolean privilegioConfigSalas = privilegiosUsuario.isConfiguracionSalasMesas(); // El valor REAL de isConfiguracionSalasMesas() para Mesero es false
    System.out.println("Privilegio Configuración Salas: " + privilegioConfigSalas);
    jTabbedPane1.setEnabledAt(configuracionSalasIndex, privilegioConfigSalas); // Esto debería ser false
    System.out.println("Pestaña Configuración Salas habilitada: " + jTabbedPane1.isEnabledAt(configuracionSalasIndex)); // ¿Es true o false?
}

        // Habilitar pestaña "Datos de la empresa"
        int datosEmpresaIndex = getTabIndex("Datos de la empresa");
        if (datosEmpresaIndex != -1) {
            boolean privilegioDatosEmpresa = privilegiosUsuario.isModificacionDatosEmpresa();
            System.out.println("Privilegio Datos Empresa: " + privilegioDatosEmpresa);
            jTabbedPane1.setEnabledAt(datosEmpresaIndex, privilegioDatosEmpresa);
            System.out.println("Pestaña Datos Empresa habilitada: " + jTabbedPane1.isEnabledAt(datosEmpresaIndex));
        }

        // Habilitar pestaña "Usuarios"
        int usuariosIndex = getTabIndex("Usuarios");
        if (usuariosIndex != -1) {
            boolean privilegioUsuarios = privilegiosUsuario.isHabilitarUsuarios();
            System.out.println("Privilegio Usuarios: " + privilegioUsuarios);
            jTabbedPane1.setEnabledAt(usuariosIndex, privilegioUsuarios);
            System.out.println("Pestaña Usuarios habilitada: " + jTabbedPane1.isEnabledAt(usuariosIndex));
        }

        // Habilitar pestaña "Empleados"
        int empleadosIndex = getTabIndex("Empleados");
        if (empleadosIndex != -1) {
            boolean privilegioEmpleados = privilegiosUsuario.isEmployeeEdition();
            System.out.println("Privilegio Empleados: " + privilegioEmpleados);
            jTabbedPane1.setEnabledAt(empleadosIndex, privilegioEmpleados);
            System.out.println("Pestaña Empleados habilitada: " + jTabbedPane1.isEnabledAt(empleadosIndex));
        }

        // Establecer la primera pestaña habilitada como la seleccionada
        for (int i = 0; i < jTabbedPane1.getTabCount(); i++) {
            if (jTabbedPane1.isEnabledAt(i)) {
                jTabbedPane1.setSelectedIndex(i);
                System.out.println("Seleccionando pestaña: " + jTabbedPane1.getTitleAt(i));
                break; // Salir del bucle una vez que se encuentra la primera pestaña habilitada
            }
        }

    } else {
        System.out.println("privilegiosUsuario ES nulo");
        JOptionPane.showMessageDialog(this, "No se pudieron cargar los privilegios del usuario. Algunas funciones pueden estar deshabilitadas.", "Advertencia", JOptionPane.WARNING_MESSAGE);
    }

    System.out.println("Finalizando aplicarPrivilegios()");
        jTabbedPane1.revalidate(); // Revalida el layout del componente
    jTabbedPane1.repaint();
}


    private void cargarPrivilegiosDelRol(String nombreRol) {
        RolDao rolDao = new RolDao();
        Rol rol = rolDao.obtenerRolPorNombre(nombreRol);

        if (rol != null) {
            Privilegio privilegioRol = rolDao.obtenerPrivilegiosPorRolId(rol.getId());

            if (privilegioRol != null) {
                privHisP.setSelected(privilegioRol.isHistorialPedidos()); // Ya debería funcionar si tu getter devuelve boolean basado en 0 o 1
                privDatEmp.setSelected(privilegioRol.isModificacionDatosEmpresa()); // Igual aquí
                privConfSal.setSelected(privilegioRol.isConfiguracionSalasMesas()); // Igual aquí
                privEditProd.setSelected(privilegioRol.isEdicionProductos()); // Igual aquí
                privOrd.setSelected(privilegioRol.isOrden()); // Igual aquí

            } else {
                desmarcarTodosLosPrivilegios();
                System.out.println("No se encontraron privilegios para el rol: " + nombreRol);
            }
        } else {
            desmarcarTodosLosPrivilegios();
            System.out.println("No se encontró el rol: " + nombreRol);
        }
    }

    private void desmarcarTodosLosPrivilegios() {
        privOrd.setSelected(false);
        privHisP.setSelected(false);
        privDatEmp.setSelected(false);
        privConfSal.setSelected(false);
        privEditProd.setSelected(false);
        // ... desmarca los demás checkboxes ...
    }

    private void cargarRolesEnComboBox() {
        RolDao rolDao = new RolDao();
        List<Rol> listaRoles = rolDao.listarRoles();
        DefaultComboBoxModel<String> modeloComboBox = new DefaultComboBoxModel<>();

        modeloComboBox.addElement("");

        for (Rol rol : listaRoles) {
            modeloComboBox.addElement(rol.getNombre());
        }
        cbxRol.setModel(modeloComboBox);
        cbxRol.setSelectedIndex(-1); // Deseleccionar cualquier rol
    }

    private void ListarProductos(JTable tabla) {
        ProductosDao prodDao = new ProductosDao();
        List<Modelo.Productos> Listar = prodDao.Listar(txtBuscarProducto.getText()); // Pasar el texto de búsqueda
        modelo = (DefaultTableModel) tabla.getModel();
        modelo.setRowCount(0);
        Object[] ob = new Object[3];
        for (int i = 0; i < Listar.size(); i++) {
            ob[0] = Listar.get(i).getId();
            ob[1] = Listar.get(i).getName();
            ob[2] = Listar.get(i).getPrice();
            modelo.addRow(ob);
        }
    }

    private void LimpiarProductos() {
        txtNombrePlato.setText("");
        txtNombrePlato.setText("");
        txtPrecioPlato.setText("");
    }

    private void LimpiarCamposEmpleado() {
        NomEmpleado.setText("");
        SalarioEmpleado.setText("");
        RolEmpleado.setSelectedIndex(-1);
        HorarioEntradaH.setSelectedIndex(-1); // Deseleccionar la hora de entrada
        HorarioEntradaM.setSelectedIndex(-1); // Deseleccionar los minutos de entrada
        HorarioSalidaH.setSelectedIndex(-1);  // Deseleccionar la hora de salida
        HorarioSalidaM.setSelectedIndex(-1);  // Deseleccionar los minutos de salida
        txtIdEmpleadoEditar.setText(""); // Opcional: Limpiar el ID de edición también
    }

    private void ListarEmpleados() {
        modeloEmpleado = (DefaultTableModel) TableUsuarios1.getModel();
        modeloEmpleado.setRowCount(0);
        List<Empleado> lista = empleadoDao.Listar();
        Object[] fila = new Object[6]; // Ahora son 6 columnas
        for (Empleado emp : lista) {
            fila[0] = emp.getId();
            fila[1] = emp.getNombre();
            fila[2] = emp.getSalario();
            fila[3] = emp.getRol();
            fila[4] = emp.getHorarioEntrada(); // Mostrar hora de entrada
            fila[5] = emp.getHorarioSalida();  // Mostrar hora de salida
            modeloEmpleado.addRow(fila);
        }
    }

    private void CargarDatosEmpresa() {
        Empresa datosEmpresa = empresaDao.obtenerDatosEmpresa();
        if (datosEmpresa != null) {
            txtNomEmpresa.setText(datosEmpresa.getNombre());
            txtDireccionConfig.setText(datosEmpresa.getDireccion());
            txtTelefonoConfig.setText(datosEmpresa.getTelefono());

            // Separar la hora de entrada y establecer los valores en los JComboBoxes
            String horarioEntrada = datosEmpresa.getHorarioEntrada();
            if (horarioEntrada != null && horarioEntrada.matches("^([01]\\d|2[0-3]):([0-5]\\d):([0-5]\\d)$")) {
                txtHorarioEntradaH.setSelectedItem(horarioEntrada.substring(0, 2));
                txtHorarioEntradaM.setSelectedItem(horarioEntrada.substring(3, 5));
            } else {
                // Manejar el caso en que el formato no es correcto o es nulo (establecer valores por defecto o mostrar un error)
                txtHorarioEntradaH.setSelectedIndex(0); // O algún valor por defecto
                txtHorarioEntradaM.setSelectedIndex(0);
            }

            // Separar la hora de salida y establecer los valores en los JComboBoxes
            String horarioSalida = datosEmpresa.getHorarioSalida();
            if (horarioSalida != null && horarioSalida.matches("^([01]\\d|2[0-3]):([0-5]\\d):([0-5]\\d)$")) {
                txtHorarioSalidaH.setSelectedItem(horarioSalida.substring(0, 2));
                txtHorarioSalidaM.setSelectedItem(horarioSalida.substring(3, 5));
            } else {
                // Manejar el caso en que el formato no es correcto o es nulo
                txtHorarioSalidaH.setSelectedIndex(0); // O algún valor por defecto
                txtHorarioSalidaM.setSelectedIndex(0);
            }

        } else {
            JOptionPane.showMessageDialog(this, "No se encontraron datos de la empresa.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void LimpiarSala() {
        txtIdSala.setText("");
        txtNombreSala.setText("");
        txtMesas.setText("");
    }

    private void panelSalas() {
        Salas.removeAll();
        Salas.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        List<Salas> listaSalas = slDao.Listar();

        for (Salas sala : listaSalas) {
            int idSala = sala.getId();
            Integer cantidadMesas = sala.getN_tables();
            String nombreSala = sala.getName(); // Obtener el nombre de la sala

            JButton botonSala = new JButton(nombreSala, new ImageIcon(getClass().getResource("/Imagenes/salas.png")));
            botonSala.setCursor(new Cursor(Cursor.HAND_CURSOR));
            botonSala.setHorizontalTextPosition(JButton.CENTER);
            botonSala.setVerticalTextPosition(JButton.BOTTOM);
            botonSala.setBackground(new Color(245, 235, 200));

            botonSala.addActionListener((ActionEvent e) -> {
                LimpiarTable();
                PanelMesas.removeAll();
                if (cantidadMesas != null) {
                    panelMesas(idSala, cantidadMesas, nombreSala); // Pasar el nombre de la sala
                    salaSeleccionada = true;
                    jTabbedPane1.setEnabledAt(getTabIndex("Mesas"), true);
                    jTabbedPane1.setSelectedIndex(getTabIndex("Mesas"));
                } else {
                    JOptionPane.showMessageDialog(null, "La sala " + nombreSala + " no tiene configurada la cantidad de mesas.");
                }
            });

            Salas.add(botonSala);
        }

        Salas.revalidate();
        Salas.repaint();
    }

    private void panelMesas(int id_sala, int cant, String nombreSala) {
        PanelMesas.removeAll();
        PanelMesas.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

        SalasDao salasDao = new SalasDao();

        //establecemos el nombre de la sala en el label
        SalaNumero.setText("Sala: " + nombreSala);

        for (int i = 1; i <= cant; i++) {
            int num_mesa = i;
            JButton boton = new JButton("MESA N°: " + i, new ImageIcon(getClass().getResource("/Imagenes/mesa.png")));
            boton.setHorizontalTextPosition(JButton.CENTER);
            boton.setVerticalTextPosition(JButton.BOTTOM);
            boton.setForeground(Color.WHITE);
            boton.setFocusable(false);
            boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            boton.setBackground(new Color(0, 102, 102));
            boton.setName(String.valueOf(num_mesa));

            boton.addActionListener((ActionEvent e) -> {
                System.out.println("Botón de mesa clickeado.");
                System.out.println("ID de sala: " + id_sala);
                System.out.println("Número de mesa: " + num_mesa);
                LimpiarTablePedido();
                ListarProductos(tblTemPlatos);

                Salas sala = salasDao.obtenerPorId(id_sala);
                if (sala != null) {
                    txtTempIdSala.setText(String.valueOf(sala.getId()));
                    System.out.println("txtTempIdSala ahora es: " + txtTempIdSala.getText());
                } else {
                    txtTempIdSala.setText("-1");
                    System.out.println("Sala con ID " + id_sala + " no encontrada.");
                }

                txtTempNumMesa.setText("" + num_mesa);
                System.out.println("txtTempNumMesa ahora es: " + txtTempNumMesa.getText());

                cargarPedidoExistenteEnOrden(num_mesa, id_sala);

                mesasSeleccionadas = true;
                jTabbedPane1.setEnabledAt(getTabIndex("Orden"), true);
                jTabbedPane1.setSelectedIndex(getTabIndex("Orden"));
            });

            PanelMesas.add(boton);
        }

        PanelMesas.revalidate();
        PanelMesas.repaint();
    }

    private void ListarSalas() {
        DefaultTableModel modelo = (DefaultTableModel) tblSalas.getModel();
        modelo.setRowCount(0); // Limpiar tabla

        List<Salas> lista = slDao.Listar(); // <<-- Ahora usa la instancia que creaste
        Object[] fila = new Object[3];

        for (Salas sl : lista) {
            fila[0] = sl.getId();
            fila[1] = sl.getName();
            fila[2] = sl.getN_tables();
            modelo.addRow(fila);
        }
    }

    private void agregarListenerTablaSalas() {
        tblSalas.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int fila = tblSalas.rowAtPoint(evt.getPoint());
                if (fila >= 0) {
                    txtIdSala.setText(tblSalas.getValueAt(fila, 0).toString());
                    txtNombreSala.setText(tblSalas.getValueAt(fila, 1).toString());
                    txtMesas.setText(tblSalas.getValueAt(fila, 2).toString());

                    salaSeleccionada = true;

                    jTabbedPane1.setEnabledAt(getTabIndex("Mesas"), true);

                }
            }
        });
    }

    public void habilitarPestanaFinalizar() {
        pedidoRealizado = true;
        jTabbedPane1.setEnabledAt(3, true);
        jTabbedPane1.setSelectedIndex(3); // Opcional: ir a la pestaña "Finalizar"
    }

    public void habilitarPestanaOrden() {
        mesasSeleccionadas = true;
        jTabbedPane1.setEnabledAt(2, true);
        jTabbedPane1.setSelectedIndex(2); // Opcional: ir a la pestaña "Orden"
    }

    private void cargarDatosFinalizarPedido(int tableId) {
        DefaultTableModel modeloFinalizar = new DefaultTableModel(new Object[]{"ID", "Nombre", "Cantidad", "Precio Unitario", "Subtotal"}, 0);
        BigDecimal totalPedido = BigDecimal.ZERO;
        OrderDetailDao orderDetailDao = new OrderDetailDao();
        DecimalFormat df = new DecimalFormat("#.##"); // Creamos el formato

        List<OrderDetail> detalles = orderDetailDao.obtenerDetallesPorMesa(tableId);

        for (OrderDetail detalle : detalles) {
            Productos producto = productsDao.obtenerProductoPorId(detalle.getProductsId());
            String nombreProducto = (producto != null) ? producto.getName() : "Producto Desconocido";
            String subtotalFormateado = df.format(detalle.getSubtotal()); // Formateamos el subtotal
            Object[] fila = {detalle.getProductsId(), nombreProducto, detalle.getQuantity(), detalle.getPrices(), subtotalFormateado}; // Usamos el subtotal formateado
            modeloFinalizar.addRow(fila);
            totalPedido = totalPedido.add(detalle.getSubtotal());
        }

        jTable7.setModel(modeloFinalizar);
        TotalFinalizar.setText("$ " + df.format(totalPedido)); // Formateamos el total a pagar y agregamos el signo $
        txtNumMesaFinalizar.setText(String.valueOf(tableId));

    }

    private void cargarComboMeseros() {
        WaitersDao waitersDao = new WaitersDao();
        List<String> listaNombres = waitersDao.listarMeserosNombres(); // Usamos el método que devuelve List<String>
        DefaultComboBoxModel<String> modelo = new DefaultComboBoxModel<>();
        for (String nombre : listaNombres) {
            modelo.addElement(nombre);
        }
        MeseroFinalizar.setModel(modelo);
    }

    private void cargarComboCajeros() {
        CashierDao cashierDao = new CashierDao();
        List<String> listaNombres = cashierDao.listarCajerosNombres(); // Usamos el método que devuelve List<String>
        DefaultComboBoxModel<String> modelo = new DefaultComboBoxModel<>();
        for (String nombre : listaNombres) {
            modelo.addElement(nombre);
        }
        CajeroFinalizar.setModel(modelo);
    }

    private void cargarComboCajas() {
        CashDao cashDao = new CashDao();
        List<CashRegister> listaCajas = cashDao.listarCajas();
        DefaultComboBoxModel<String> modelo = new DefaultComboBoxModel<>();
        for (CashRegister caja : listaCajas) {
            modelo.addElement(String.valueOf(caja.getId())); // Convertimos el Integer a String
        }
        Caja.setModel(modelo);
    }

    private void TotalPagar(JTable tabla, JLabel label) {
        double totalPagar = 0.00;
        int numFila = tabla.getRowCount();
        for (int i = 0; i < numFila; i++) {
            Object subtotalObj = tabla.getModel().getValueAt(i, 4);
            if (subtotalObj != null) {
                try {
                    double subtotal = Double.parseDouble(String.valueOf(subtotalObj));
                    totalPagar += subtotal;
                } catch (NumberFormatException e) {
                    System.err.println("Error al parsear el subtotal: " + e.getMessage());
                }
            }
        }
        // Formatear el total con el símbolo de dólar
        label.setText("$ " + String.format("%.2f", totalPagar));
    }

    private void cargarPedidoExistenteEnOrden(int mesaId, int salaId) {
        DefaultTableModel modelo = (DefaultTableModel) tableMenu.getModel();
        modelo.setRowCount(0); // Limpiar la tabla

        OrderDetailDao orderDetailDao = new OrderDetailDao();
        List<OrderDetail> detalles = orderDetailDao.obtenerDetallesPendientesPorMesaYSala(mesaId, salaId);

        for (OrderDetail detalle : detalles) {
            Productos producto = productsDao.obtenerProductoPorId(detalle.getProductsId());
            if (producto != null) {
                Object[] fila = {
                    producto.getId(),
                    producto.getName(),
                    detalle.getQuantity(),
                    producto.getPrice(), // Asumiendo que tienes el precio en la tabla Productos
                    detalle.getSubtotal()
                };
                modelo.addRow(fila);
            }
        }
        txtTempNumMesa.setText(String.valueOf(mesaId)); // Mostrar el número de mesa en la orden
        // Si tienes un campo para mostrar el número de sala en la orden, también lo actualizas aquí
    }

    private void cargarTablaProductosMenu() {
        modeloTemPlatos = new DefaultTableModel(new String[]{"ID", "Nombre", "Precio"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Esto hace que todas las celdas no sean editables
            }
        };
        List<Object[]> productos = pDao.listarProductosParaMenu();
        for (Object[] producto : productos) {
            modeloTemPlatos.addRow(producto);
        }
        tblTemPlatos.setModel(modeloTemPlatos);
    }

    public void cargarHistorialPedidos() {
        DefaultTableModel modeloTabla = (DefaultTableModel) TablePedidos.getModel();
        modeloTabla.setRowCount(0); // Limpiar las filas existentes

        OrderDao orderDao = new OrderDao();
        List<Order> historialOrdenes = orderDao.obtenerHistorialOrdenes();
        DecimalFormat df = new DecimalFormat("0.##");

        for (Order orden : historialOrdenes) {
            Object[] fila = {
                orden.getId(), // Columna 0: ID
                orden.getRoom(), // Columna 1: Sala
                orden.getTableId(), // Columna 2: Mesa
                orden.getCash(), // Columna 3: Cajero
                orden.getCashRegister(), // Columna 4: Caja
                orden.getWaiter(), // Columna 5: Mesero
                df.format(orden.getTotal()), // Columna 6: Total
                orden.getHora(), // Columna 7: Hora
                orden.getFecha() // Columna 8: Fecha
            };
            modeloTabla.addRow(fila);
        }
    }
// Dentro de tu clase Sistema.java

    private void cargarComboEmpleadosUser() {
        List<String> nombres = empleadoDao.ListarNombresEmpleados();
        EmpleadosUser.removeAllItems(); // Limpiar elementos previos
        EmpleadosUser.addItem("");
        for (String nombre : nombres) {
            EmpleadosUser.addItem(nombre);
        }
        EmpleadosUser.setSelectedIndex(-1); // Deseleccionar cualquier elemento
    }

    public void cargarUsuariosEnTabla() {
        DefaultTableModel modeloTabla = new DefaultTableModel();
        modeloTabla.addColumn("ID");
        modeloTabla.addColumn("ID Empleado");
        modeloTabla.addColumn("Nombre Usuario");
        modeloTabla.addColumn("Contraseña");

        List<Usuario> listaUsuarios = usuarioDao.ListarUsuarios();

        for (Usuario usuario : listaUsuarios) {
            Object[] fila = new Object[4];
            fila[0] = usuario.getId();
            fila[1] = usuario.getEmpleadoId();
            fila[2] = usuario.getNombreUsuario();
            fila[3] = usuario.getPassword();
            modeloTabla.addRow(fila);
        }

        TableUsuarios.setModel(modeloTabla);
    }

    private void limpiarCamposNuevoUsuario() {
        EmpleadosUser.setSelectedIndex(-1);
        txtNombre.setText("");
        txtContraseña.setText("");
    }

    private int obtenerCashId() {
        //  para obtener el ID del cash
        return 1; // Reemplazar con tu implementación
    }

    private int obtenerTableIdSeleccionada() {
        //  para obtener el ID de la mesa seleccionada
        return 1; // Reemplazar con tu implementación
    }

    private int obtenerWaiterId() {
        //  para obtener el ID del mesero
        return 1; // Reemplazar con tu implementación
    }

    private int obtenerCashRegisterId() {
        //  para obtener el ID del registro de caja
        return 1; // Reemplazar con tu implementación
    }
}
