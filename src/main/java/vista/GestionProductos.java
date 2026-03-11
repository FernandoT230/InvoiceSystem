package vista;

import controlador.ProductoControlador;
import controlador.InventarioControlador;
import modelo.Ingrediente;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class GestionProductos extends JFrame {
    private final String nombreEmpleado;
    private final String usuarioEmpleado;

    // Paleta de colores
    private static final Color COLOR_SLATE = new Color(0x77, 0x87, 0x8B);
    private static final Color COLOR_DARK_SLATE = new Color(0x30, 0x52, 0x52);
    private static final Color COLOR_GUNMETAL = new Color(0x37, 0x3E, 0x40);
    private static final Color COLOR_TEAL = new Color(0x48, 0x82, 0x86);
    private static final Color COLOR_TEXT_LIGHT = Color.WHITE;

    private ProductoControlador productoControlador;
    private DefaultTableModel tableModel;
    private JTable productosTable;
    private JTextField codigoField;
    private JTextField nombreField;
    private JTextField precioField;
    private JComboBox<String> tipoCombo;
    private JComboBox<String> ingredienteCombo;
    private List<String> ingredientesDisponibles;

    public GestionProductos(String nombreEmpleado, String usuarioEmpleado) {
        this.nombreEmpleado = nombreEmpleado;
        this.usuarioEmpleado = usuarioEmpleado;
        this.productoControlador = new ProductoControlador();
        
        setTitle("El Ktire - Gestión de Productos");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setResizable(false);

        cargarIngredientes();
        initComponents();
        cargarProductos();
    }

    private void cargarIngredientes() {
        InventarioControlador invControlador = new InventarioControlador();
        List<Ingrediente> ingredientes = invControlador.obtenerTodosIngredientes();
        ingredientesDisponibles = new java.util.ArrayList<>();
        for (Ingrediente ing : ingredientes) {
            ingredientesDisponibles.add(ing.getNomIngrediente());
        }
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
        JLabel titulo = new JLabel("Gestión de Productos");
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

        JLabel titulo = new JLabel("Datos del Producto");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        titulo.setForeground(COLOR_GUNMETAL);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(titulo);
        panel.add(Box.createVerticalStrut(15));

        // Código
        panel.add(crearCampo("Código:", 150));
        codigoField = new JTextField();
        codigoField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        codigoField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        panel.add(codigoField);
        panel.add(Box.createVerticalStrut(10));

        // Nombre
        panel.add(crearCampo("Nombre:", 150));
        nombreField = new JTextField();
        nombreField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        nombreField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        panel.add(nombreField);
        panel.add(Box.createVerticalStrut(10));

        // Precio
        panel.add(crearCampo("Precio (US$):", 150));
        precioField = new JTextField();
        precioField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        precioField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        panel.add(precioField);
        panel.add(Box.createVerticalStrut(10));

        // Tipo
        panel.add(crearCampo("Tipo:", 150));
        tipoCombo = new JComboBox<>(new String[]{"Combo", "Pizza", "Bebida", "Extra"});
        tipoCombo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tipoCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        panel.add(tipoCombo);
        panel.add(Box.createVerticalStrut(10));

        // Ingrediente
        panel.add(crearCampo("Ingrediente:", 150));
        ingredienteCombo = new JComboBox<>(ingredientesDisponibles.toArray(new String[0]));
        ingredienteCombo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        ingredienteCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        panel.add(ingredienteCombo);
        panel.add(Box.createVerticalStrut(20));

        // Botones
        JPanel botonesPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        botonesPanel.setOpaque(false);
        botonesPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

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
        btnGuardar.addActionListener(e -> guardarProducto());
        botonesPanel.add(btnGuardar);

        JButton btnEditar = new JButton("Editar");
        btnEditar.setBackground(COLOR_TEAL);
        btnEditar.setForeground(COLOR_TEXT_LIGHT);
        btnEditar.setFocusPainted(false);
        btnEditar.addActionListener(e -> editarProducto());
        botonesPanel.add(btnEditar);

        JButton btnEliminar = new JButton("Eliminar");
        btnEliminar.setBackground(new Color(178, 34, 34));
        btnEliminar.setForeground(COLOR_TEXT_LIGHT);
        btnEliminar.setFocusPainted(false);
        btnEliminar.addActionListener(e -> eliminarProducto());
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

        JLabel titulo = new JLabel("Lista de Productos");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        titulo.setForeground(COLOR_GUNMETAL);
        panel.add(titulo, BorderLayout.NORTH);

        String[] columnas = {"Código", "Nombre", "Precio (US$)", "Tipo", "Ingrediente"};
        tableModel = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        productosTable = new JTable(tableModel);
        productosTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        productosTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        productosTable.getTableHeader().setBackground(COLOR_DARK_SLATE);
        productosTable.getTableHeader().setForeground(COLOR_TEXT_LIGHT);
        productosTable.setRowHeight(24);
        productosTable.setSelectionBackground(COLOR_SLATE);
        productosTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productosTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarProductoSeleccionado();
            }
        });

        // Ajustar anchos de columnas
        productosTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        productosTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        productosTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        productosTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        productosTable.getColumnModel().getColumn(4).setPreferredWidth(120);

        JScrollPane scrollPane = new JScrollPane(productosTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(COLOR_GUNMETAL));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void cargarProductos() {
        tableModel.setRowCount(0);
        List<Object[]> productos = productoControlador.obtenerTodosProductosCompletos();
        for (Object[] producto : productos) {
            tableModel.addRow(new Object[]{
                    producto[0], // código
                    producto[1], // nombre
                    String.format("%.2f", producto[2]), // precio
                    producto[3], // tipo
                    producto[4]  // ingrediente
            });
        }
    }

    private void cargarProductoSeleccionado() {
        int fila = productosTable.getSelectedRow();
        if (fila >= 0) {
            String codigo = (String) tableModel.getValueAt(fila, 0);
            Object[] datos = productoControlador.obtenerDatosCompletos(codigo);
            if (datos != null) {
                codigoField.setText((String) datos[0]);
                nombreField.setText((String) datos[1]);
                precioField.setText(String.format("%.2f", datos[2]));
                tipoCombo.setSelectedItem(datos[3]);
                ingredienteCombo.setSelectedItem(datos[4]);
            }
        }
    }

    private void limpiarFormulario() {
        codigoField.setText("");
        nombreField.setText("");
        precioField.setText("");
        tipoCombo.setSelectedIndex(0);
        if (ingredienteCombo.getItemCount() > 0) {
            ingredienteCombo.setSelectedIndex(0);
        }
        productosTable.clearSelection();
    }

    private void guardarProducto() {
        String codigo = codigoField.getText().trim();
        String nombre = nombreField.getText().trim();
        String precioStr = precioField.getText().trim();

        if (codigo.isEmpty() || nombre.isEmpty() || precioStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor complete todos los campos.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            double precio = Double.parseDouble(precioStr);
            if (precio < 0) {
                throw new NumberFormatException();
            }

            String tipo = (String) tipoCombo.getSelectedItem();
            String ingrediente = (String) ingredienteCombo.getSelectedItem();

            if (productoControlador.buscarProductoPorCodigo(codigo) != null) {
                JOptionPane.showMessageDialog(this, "Ya existe un producto con ese código. Use Editar para modificar.", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (productoControlador.crearProducto(codigo, nombre, precio, tipo, ingrediente)) {
                JOptionPane.showMessageDialog(this, "Producto creado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarProductos();
                limpiarFormulario();
            } else {
                JOptionPane.showMessageDialog(this, "Error al crear el producto.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Por favor ingrese un precio válido (número mayor o igual a 0).", 
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editarProducto() {
        String codigo = codigoField.getText().trim();
        String nombre = nombreField.getText().trim();
        String precioStr = precioField.getText().trim();

        if (codigo.isEmpty() || nombre.isEmpty() || precioStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor complete todos los campos y seleccione un producto.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (productoControlador.buscarProductoPorCodigo(codigo) == null) {
            JOptionPane.showMessageDialog(this, "No existe un producto con ese código. Use Guardar para crear uno nuevo.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            double precio = Double.parseDouble(precioStr);
            if (precio < 0) {
                throw new NumberFormatException();
            }

            String tipo = (String) tipoCombo.getSelectedItem();
            String ingrediente = (String) ingredienteCombo.getSelectedItem();

            if (productoControlador.actualizarProducto(codigo, nombre, precio, tipo, ingrediente)) {
                JOptionPane.showMessageDialog(this, "Producto actualizado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarProductos();
                limpiarFormulario();
            } else {
                JOptionPane.showMessageDialog(this, "Error al actualizar el producto.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Por favor ingrese un precio válido (número mayor o igual a 0).", 
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarProducto() {
        String codigo = codigoField.getText().trim();

        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor seleccione un producto para eliminar.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirmar = JOptionPane.showConfirmDialog(this, 
                "¿Está seguro que desea eliminar el producto " + codigo + "?", 
                "Confirmar eliminación", 
                JOptionPane.YES_NO_OPTION);

        if (confirmar == JOptionPane.YES_OPTION) {
            if (productoControlador.eliminarProducto(codigo)) {
                JOptionPane.showMessageDialog(this, "Producto eliminado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarProductos();
                limpiarFormulario();
            } else {
                JOptionPane.showMessageDialog(this, "Error al eliminar el producto. Verifique que no esté siendo usado en facturas.", 
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

