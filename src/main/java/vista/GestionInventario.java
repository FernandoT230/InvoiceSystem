package vista;

import controlador.InventarioControlador;
import modelo.Ingrediente;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class GestionInventario extends JFrame {
    private final String nombreEmpleado;
    private final String usuarioEmpleado;

    // Paleta de colores
    private static final Color COLOR_SLATE = new Color(0x77, 0x87, 0x8B);
    private static final Color COLOR_DARK_SLATE = new Color(0x30, 0x52, 0x52);
    private static final Color COLOR_GUNMETAL = new Color(0x37, 0x3E, 0x40);
    private static final Color COLOR_TEAL = new Color(0x48, 0x82, 0x86);
    private static final Color COLOR_TEXT_LIGHT = Color.WHITE;

    private InventarioControlador inventarioControlador;
    private DefaultTableModel tableModel;
    private JTable inventarioTable;
    private JTextField nombreField;
    private JTextField stockField;

    public GestionInventario(String nombreEmpleado, String usuarioEmpleado) {
        this.nombreEmpleado = nombreEmpleado;
        this.usuarioEmpleado = usuarioEmpleado;
        this.inventarioControlador = new InventarioControlador();
        
        setTitle("El Ktire - Gestión de Inventario");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setResizable(false);

        initComponents();
        cargarInventario();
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
        JLabel titulo = new JLabel("Gestión de Inventario de Ingredientes");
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

        JLabel titulo = new JLabel("Actualizar Stock");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        titulo.setForeground(COLOR_GUNMETAL);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(titulo);
        panel.add(Box.createVerticalStrut(15));

        // Nombre del ingrediente
        panel.add(crearCampo("Ingrediente:", 150));
        nombreField = new JTextField();
        nombreField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        nombreField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        nombreField.setEditable(false); // Solo lectura, se selecciona desde la tabla
        panel.add(nombreField);
        panel.add(Box.createVerticalStrut(10));

        // Stock disponible
        panel.add(crearCampo("Stock Disponible:", 150));
        stockField = new JTextField();
        stockField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        stockField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        panel.add(stockField);
        panel.add(Box.createVerticalStrut(20));

        // Botones
        JPanel botonesPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        botonesPanel.setOpaque(false);
        botonesPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JButton btnActualizar = new JButton("Actualizar Stock");
        btnActualizar.setBackground(COLOR_TEAL);
        btnActualizar.setForeground(COLOR_TEXT_LIGHT);
        btnActualizar.setFocusPainted(false);
        btnActualizar.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnActualizar.addActionListener(e -> actualizarStock());
        botonesPanel.add(btnActualizar);

        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.setBackground(COLOR_DARK_SLATE);
        btnLimpiar.setForeground(COLOR_TEXT_LIGHT);
        btnLimpiar.setFocusPainted(false);
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        botonesPanel.add(btnLimpiar);

        panel.add(botonesPanel);
        panel.add(Box.createVerticalGlue());

        // Información adicional
        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_GUNMETAL, 1),
                "Información",
                0, 0,
                new Font("SansSerif", Font.BOLD, 14),
                COLOR_GUNMETAL));

        JLabel infoLabel = new JLabel("<html><p style='width:200px'>Seleccione un ingrediente de la tabla para actualizar su stock disponible.</p></html>");
        infoLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        infoLabel.setForeground(COLOR_GUNMETAL);
        infoPanel.add(infoLabel);

        panel.add(Box.createVerticalStrut(20));
        panel.add(infoPanel);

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

        JLabel titulo = new JLabel("Inventario de Ingredientes");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        titulo.setForeground(COLOR_GUNMETAL);
        panel.add(titulo, BorderLayout.NORTH);

        String[] columnas = {"Ingrediente", "Stock Disponible"};
        tableModel = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        inventarioTable = new JTable(tableModel);
        inventarioTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        inventarioTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        inventarioTable.getTableHeader().setBackground(COLOR_DARK_SLATE);
        inventarioTable.getTableHeader().setForeground(COLOR_TEXT_LIGHT);
        inventarioTable.setRowHeight(24);
        inventarioTable.setSelectionBackground(COLOR_SLATE);
        inventarioTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        inventarioTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarIngredienteSeleccionado();
            }
        });

        // Ajustar anchos de columnas
        inventarioTable.getColumnModel().getColumn(0).setPreferredWidth(250);
        inventarioTable.getColumnModel().getColumn(1).setPreferredWidth(150);

        // Renderer para destacar stock bajo
        inventarioTable.getColumnModel().getColumn(1).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected && value != null) {
                    try {
                        double stock = Double.parseDouble(value.toString());
                        if (stock < 50) {
                            c.setBackground(new Color(255, 200, 200)); // Rojo claro para stock bajo
                            c.setForeground(Color.BLACK);
                        } else {
                            c.setBackground(Color.WHITE);
                            c.setForeground(Color.BLACK);
                        }
                    } catch (NumberFormatException ex) {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(inventarioTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(COLOR_GUNMETAL));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void cargarInventario() {
        tableModel.setRowCount(0);
        List<Ingrediente> ingredientes = inventarioControlador.obtenerTodosIngredientes();
        for (Ingrediente ingrediente : ingredientes) {
            tableModel.addRow(new Object[]{
                    ingrediente.getNomIngrediente(),
                    String.format("%.2f", ingrediente.getStockDisponible())
            });
        }
    }

    private void cargarIngredienteSeleccionado() {
        int fila = inventarioTable.getSelectedRow();
        if (fila >= 0) {
            String nombre = (String) tableModel.getValueAt(fila, 0);
            String stock = (String) tableModel.getValueAt(fila, 1);
            nombreField.setText(nombre);
            stockField.setText(stock);
        }
    }

    private void limpiarFormulario() {
        nombreField.setText("");
        stockField.setText("");
        inventarioTable.clearSelection();
    }

    private void actualizarStock() {
        String nombre = nombreField.getText().trim();
        String stockStr = stockField.getText().trim();

        if (nombre.isEmpty() || stockStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor seleccione un ingrediente e ingrese el stock.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            double nuevoStock = Double.parseDouble(stockStr);
            if (nuevoStock < 0) {
                throw new NumberFormatException();
            }

            if (inventarioControlador.actualizarStock(nombre, nuevoStock)) {
                JOptionPane.showMessageDialog(this, "Stock actualizado exitosamente.", 
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarInventario();
                limpiarFormulario();
            } else {
                JOptionPane.showMessageDialog(this, "Error al actualizar el stock.", 
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Por favor ingrese un valor de stock válido (número mayor o igual a 0).", 
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

