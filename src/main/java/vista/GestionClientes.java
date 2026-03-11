package vista;

import controlador.ClienteControlador;
import modelo.Cliente;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class GestionClientes extends JFrame {
    private final String nombreEmpleado;
    private final String usuarioEmpleado;

    // Paleta de colores
    private static final Color COLOR_SLATE = new Color(0x77, 0x87, 0x8B);
    private static final Color COLOR_DARK_SLATE = new Color(0x30, 0x52, 0x52);
    private static final Color COLOR_GUNMETAL = new Color(0x37, 0x3E, 0x40);
    private static final Color COLOR_TEAL = new Color(0x48, 0x82, 0x86);
    private static final Color COLOR_TEXT_LIGHT = Color.WHITE;

    private ClienteControlador clienteControlador;
    private DefaultTableModel tableModel;
    private JTable clientesTable;
    private JTextField cedulaField;
    private JTextField nombreField;
    private JTextField apellidoField;
    private JTextField telefonoField;
    private JTextField direccionField;

    public GestionClientes(String nombreEmpleado, String usuarioEmpleado) {
        this.nombreEmpleado = nombreEmpleado;
        this.usuarioEmpleado = usuarioEmpleado;
        this.clienteControlador = new ClienteControlador();
        
        setTitle("El Ktire - Gestión de Clientes");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setResizable(false);

        initComponents();
        cargarClientes();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Panel principal
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(COLOR_SLATE);
        mainPanel.setLayout(new BorderLayout(0, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Panel superior con título y botón volver
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        JLabel titulo = new JLabel("Gestión de Clientes");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 28));
        titulo.setForeground(COLOR_TEXT_LIGHT);
        topPanel.add(titulo, BorderLayout.WEST);

        JButton volverBtn = new JButton("← Volver al Menú");
        volverBtn.setBackground(COLOR_TEAL);
        volverBtn.setForeground(COLOR_TEXT_LIGHT);
        volverBtn.setFocusPainted(false);
        volverBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        volverBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        volverBtn.addActionListener(e -> {
            this.dispose();
            new MenuPrincipal(nombreEmpleado, usuarioEmpleado).setVisible(true);
        });
        topPanel.add(volverBtn, BorderLayout.EAST);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Panel central con formulario y tabla
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        centerPanel.setOpaque(false);

        // Panel izquierdo - Formulario
        JPanel formPanel = crearPanelFormulario();
        centerPanel.add(formPanel);

        // Panel derecho - Tabla
        JPanel tablePanel = crearPanelTabla();
        centerPanel.add(tablePanel);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_GUNMETAL),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("Datos del Cliente");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        titulo.setForeground(COLOR_GUNMETAL);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(titulo);
        panel.add(Box.createVerticalStrut(15));

        // Cédula
        panel.add(crearCampo("Cédula:", 150));
        cedulaField = new JTextField();
        cedulaField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        cedulaField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        panel.add(cedulaField);
        panel.add(Box.createVerticalStrut(10));

        // Nombre
        panel.add(crearCampo("Nombre:", 150));
        nombreField = new JTextField();
        nombreField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        nombreField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        panel.add(nombreField);
        panel.add(Box.createVerticalStrut(10));

        // Apellido
        panel.add(crearCampo("Apellido:", 150));
        apellidoField = new JTextField();
        apellidoField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        apellidoField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        panel.add(apellidoField);
        panel.add(Box.createVerticalStrut(10));

        // Teléfono
        panel.add(crearCampo("Teléfono:", 150));
        telefonoField = new JTextField();
        telefonoField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        telefonoField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        panel.add(telefonoField);
        panel.add(Box.createVerticalStrut(10));

        // Dirección
        panel.add(crearCampo("Dirección:", 150));
        direccionField = new JTextField();
        direccionField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        direccionField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        panel.add(direccionField);
        panel.add(Box.createVerticalStrut(20));

        // Botones
        JPanel botonesPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        botonesPanel.setOpaque(false);
        botonesPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.setBackground(COLOR_DARK_SLATE);
        btnBuscar.setForeground(COLOR_TEXT_LIGHT);
        btnBuscar.setFocusPainted(false);
        btnBuscar.addActionListener(e -> buscarCliente());
        botonesPanel.add(btnBuscar);

        JButton btnNuevo = new JButton("Nuevo");
        btnNuevo.setBackground(COLOR_DARK_SLATE);
        btnNuevo.setForeground(COLOR_TEXT_LIGHT);
        btnNuevo.setFocusPainted(false);
        btnNuevo.addActionListener(e -> limpiarFormulario());
        botonesPanel.add(btnNuevo);

        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.setBackground(COLOR_TEAL);
        btnGuardar.setForeground(COLOR_TEXT_LIGHT);
        btnGuardar.setFocusPainted(false);
        btnGuardar.addActionListener(e -> guardarCliente());
        botonesPanel.add(btnGuardar);

        JButton btnEditar = new JButton("Editar");
        btnEditar.setBackground(COLOR_TEAL);
        btnEditar.setForeground(COLOR_TEXT_LIGHT);
        btnEditar.setFocusPainted(false);
        btnEditar.addActionListener(e -> editarCliente());
        botonesPanel.add(btnEditar);

        JButton btnEliminar = new JButton("Eliminar");
        btnEliminar.setBackground(new Color(178, 34, 34));
        btnEliminar.setForeground(COLOR_TEXT_LIGHT);
        btnEliminar.setFocusPainted(false);
        btnEliminar.addActionListener(e -> eliminarCliente());
        botonesPanel.add(btnEliminar);

        panel.add(botonesPanel);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JLabel crearCampo(String texto, int ancho) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        label.setForeground(COLOR_GUNMETAL);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setPreferredSize(new Dimension(ancho, 25));
        return label;
    }

    private JPanel crearPanelTabla() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_GUNMETAL),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JLabel titulo = new JLabel("Lista de Clientes");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        titulo.setForeground(COLOR_GUNMETAL);
        panel.add(titulo, BorderLayout.NORTH);

        String[] columnas = {"Cédula", "Nombre", "Apellido", "Teléfono", "Dirección"};
        tableModel = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        clientesTable = new JTable(tableModel);
        clientesTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        clientesTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        clientesTable.getTableHeader().setBackground(COLOR_DARK_SLATE);
        clientesTable.getTableHeader().setForeground(COLOR_TEXT_LIGHT);
        clientesTable.setRowHeight(24);
        clientesTable.setSelectionBackground(COLOR_SLATE);
        clientesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        clientesTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarClienteSeleccionado();
            }
        });

        // Ajustar anchos de columnas
        clientesTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        clientesTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        clientesTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        clientesTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        clientesTable.getColumnModel().getColumn(4).setPreferredWidth(200);

        JScrollPane scrollPane = new JScrollPane(clientesTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(COLOR_GUNMETAL));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void cargarClientes() {
        tableModel.setRowCount(0);
        java.util.List<Cliente> clientes = clienteControlador.listarTodosClientes();
        for (Cliente cliente : clientes) {
            tableModel.addRow(new Object[]{
                    cliente.getCedula(),
                    cliente.getNombre(),
                    cliente.getApellido(),
                    cliente.getTelefono(),
                    cliente.getDireccion()
            });
        }
    }

    private void cargarClienteSeleccionado() {
        int fila = clientesTable.getSelectedRow();
        if (fila >= 0) {
            String cedula = (String) tableModel.getValueAt(fila, 0);
            Cliente cliente = clienteControlador.buscarClientePorCedula(cedula);
            if (cliente != null) {
                cedulaField.setText(cliente.getCedula());
                nombreField.setText(cliente.getNombre());
                apellidoField.setText(cliente.getApellido());
                telefonoField.setText(cliente.getTelefono());
                direccionField.setText(cliente.getDireccion());
                cedulaField.setEditable(false); // No permitir editar cédula
            }
        }
    }

    private void limpiarFormulario() {
        cedulaField.setText("");
        nombreField.setText("");
        apellidoField.setText("");
        telefonoField.setText("");
        direccionField.setText("");
        cedulaField.setEditable(true);
        clientesTable.clearSelection();
    }

    private void buscarCliente() {
        String cedula = cedulaField.getText().trim();
        if (cedula.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor ingrese una cédula.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Cliente cliente = clienteControlador.buscarClientePorCedula(cedula);
        if (cliente != null) {
            nombreField.setText(cliente.getNombre());
            apellidoField.setText(cliente.getApellido());
            telefonoField.setText(cliente.getTelefono());
            direccionField.setText(cliente.getDireccion());
            cedulaField.setEditable(false);
            
            // Seleccionar en la tabla si está visible
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                if (tableModel.getValueAt(i, 0).equals(cedula)) {
                    clientesTable.setRowSelectionInterval(i, i);
                    break;
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Cliente no encontrado.", "Información", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cedulaField.setText(cedula);
        }
    }

    private void guardarCliente() {
        String cedula = cedulaField.getText().trim();
        String nombre = nombreField.getText().trim();
        String apellido = apellidoField.getText().trim();
        String telefono = telefonoField.getText().trim();
        String direccion = direccionField.getText().trim();

        if (cedula.isEmpty() || nombre.isEmpty() || apellido.isEmpty() || telefono.isEmpty() || direccion.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor complete todos los campos.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Cliente cliente = new Cliente(cedula, nombre, apellido, telefono, direccion);

        if (clienteControlador.buscarClientePorCedula(cedula) != null) {
            JOptionPane.showMessageDialog(this, "Ya existe un cliente con esa cédula. Use Editar para modificar.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (clienteControlador.crearCliente(cliente)) {
            JOptionPane.showMessageDialog(this, "Cliente creado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarClientes();
            limpiarFormulario();
        } else {
            JOptionPane.showMessageDialog(this, "Error al crear el cliente.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editarCliente() {
        String cedula = cedulaField.getText().trim();
        String nombre = nombreField.getText().trim();
        String apellido = apellidoField.getText().trim();
        String telefono = telefonoField.getText().trim();
        String direccion = direccionField.getText().trim();

        if (cedula.isEmpty() || nombre.isEmpty() || apellido.isEmpty() || telefono.isEmpty() || direccion.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor complete todos los campos.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (clienteControlador.buscarClientePorCedula(cedula) == null) {
            JOptionPane.showMessageDialog(this, "No existe un cliente con esa cédula. Use Guardar para crear uno nuevo.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Cliente cliente = new Cliente(cedula, nombre, apellido, telefono, direccion);

        if (clienteControlador.actualizarCliente(cliente)) {
            JOptionPane.showMessageDialog(this, "Cliente actualizado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarClientes();
            limpiarFormulario();
        } else {
            JOptionPane.showMessageDialog(this, "Error al actualizar el cliente.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarCliente() {
        String cedula = cedulaField.getText().trim();

        if (cedula.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor seleccione o busque un cliente para eliminar.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirmar = JOptionPane.showConfirmDialog(this, 
                "¿Está seguro que desea eliminar el cliente con cédula " + cedula + "?", 
                "Confirmar eliminación", 
                JOptionPane.YES_NO_OPTION);

        if (confirmar == JOptionPane.YES_OPTION) {
            if (clienteControlador.eliminarCliente(cedula)) {
                JOptionPane.showMessageDialog(this, "Cliente eliminado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarClientes();
                limpiarFormulario();
            } else {
                JOptionPane.showMessageDialog(this, "Error al eliminar el cliente. Verifique que no esté siendo usado en facturas.", 
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

