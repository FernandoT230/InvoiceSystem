package vista;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import controlador.ClienteControlador;
import controlador.ProductoControlador;
import controlador.FacturaControlador;
import modelo.Cliente;
import modelo.Producto;

public class Facturacion extends JFrame {
    private String nombreEmpleado;
    private String usuarioEmpleado;

    // Paleta de colores
    private static final Color COLOR_SLATE = new Color(0x77, 0x87, 0x8B);
    private static final Color COLOR_DARK_SLATE = new Color(0x30, 0x52, 0x52);
    private static final Color COLOR_GUNMETAL = new Color(0x37, 0x3E, 0x40);
    private static final Color COLOR_TEAL = new Color(0x48, 0x82, 0x86);
    private static final Color COLOR_TEXT_LIGHT = Color.WHITE;
    
    // Componentes de cliente
    private JTextField cedulaField;
    private JTextField nombreField;
    private JTextField telefonoField;
    private JTextField direccionField;
    private JButton buscarClienteBtn;
    private JButton nuevoClienteBtn;
    
    // Componentes de productos
    private JComboBox<String> productoCombo;
    private JSpinner cantidadSpinner;
    private JButton agregarProductoBtn;
    private JTable productosTable;
    private DefaultTableModel tableModel;
    private JLabel totalLabel;
    private JLabel totalUsdLabel;
    private JLabel tasaLabel;
    
    // Información de factura
    private JLabel fechaLabel;
    private JLabel numFacturaLabel;
    private JLabel vendedorLabel;
    private String codigoFacturaActual; // Código de factura asignado a esta sesión
    
    // Lista de productos en la factura
    private List<ProductoFactura> productosFactura;
    
    // Datos fijos de la empresa para el imprimible
    private static final String EMPRESA_NOMBRE = "EMPRESA EJEMPLO C.A.";
    private static final String EMPRESA_RIF = "J-00000000-0";
    private static final String EMPRESA_DIRECCION = "AVENIDA BOLÍVAR... ESTADO ZULIA  TELÉFONOS: 0000-0000000";
    
    // Controladores
    private ClienteControlador clienteControlador;
    private ProductoControlador productoControlador;
    private FacturaControlador facturaControlador;
    private List<Producto> productosDisponibles;
    
    // Clase interna para productos en factura
    private class ProductoFactura {
        String codProducto;
        String nombre;
        int cantidad;
        double precioUnitario;
        double subtotal;
        
        ProductoFactura(String codProducto, String nombre, int cantidad, double precioUnitario) {
            this.codProducto = codProducto;
            this.nombre = nombre;
            this.cantidad = cantidad;
            this.precioUnitario = precioUnitario;
            this.subtotal = cantidad * precioUnitario;
        }
    }
    
    public Facturacion() {
        this("Usuario", "usuario");
    }
    
    public Facturacion(String nombreEmpleado, String usuarioEmpleado) {
        this.nombreEmpleado = nombreEmpleado;
        this.usuarioEmpleado = usuarioEmpleado;
        this.productosFactura = new ArrayList<>();
        this.clienteControlador = new ClienteControlador();
        this.productoControlador = new ProductoControlador();
        this.facturaControlador = new FacturaControlador();
        
        setTitle("El Ktire - Facturación");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Cargar productos disponibles
        productosDisponibles = productoControlador.obtenerTodosProductos();
        if (productosDisponibles.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay productos configurados en la base de datos.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            productosFactura = new ArrayList<>();
        }
        initComponents();
        actualizarInformacionFactura();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // Panel principal con fondo Slate Grey
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(COLOR_SLATE);
        mainPanel.setLayout(new BorderLayout(0, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Panel superior con título
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        JLabel titulo = new JLabel("Sistema de Facturación");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 28));
        titulo.setForeground(COLOR_TEXT_LIGHT);
        topPanel.add(titulo, BorderLayout.WEST);
        
        // Botón volver al menú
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
        
        // Panel central con dos columnas
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        centerPanel.setOpaque(false);
        
        // Panel izquierdo - Información del cliente
        JPanel clientePanel = crearPanelCliente();
        centerPanel.add(clientePanel);
        
        // Panel derecho - Productos y factura
        JPanel facturaPanel = crearPanelFactura();
        centerPanel.add(facturaPanel);
        
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        // Panel inferior con botones de acción
        JPanel bottomPanel = crearPanelBotones();
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JPanel crearPanelCliente() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_GUNMETAL),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        
        // Título
        JLabel titulo = new JLabel("Información del Cliente");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        titulo.setForeground(COLOR_GUNMETAL);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(titulo);
        panel.add(Box.createVerticalStrut(15));
        
        // Campo Cédula
        JPanel cedulaPanel = crearCampoFormulario("Cédula:", 150);
        cedulaField = new JTextField();
        cedulaField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        cedulaField.setPreferredSize(new Dimension(200, 30));
        cedulaField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        ((JPanel) cedulaPanel.getComponent(1)).add(cedulaField);
        panel.add(cedulaPanel);
        panel.add(Box.createVerticalStrut(10));
        
        // Botones buscar/nuevo cliente
        JPanel botonesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        botonesPanel.setOpaque(false);
        botonesPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        buscarClienteBtn = new JButton("Buscar Cliente");
        buscarClienteBtn.setBackground(COLOR_TEAL);
        buscarClienteBtn.setForeground(COLOR_TEXT_LIGHT);
        buscarClienteBtn.setFocusPainted(false);
        buscarClienteBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        buscarClienteBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        buscarClienteBtn.addActionListener(e -> buscarCliente());
        botonesPanel.add(buscarClienteBtn);
        botonesPanel.add(Box.createHorizontalStrut(10));
        nuevoClienteBtn = new JButton("Nuevo Cliente");
        nuevoClienteBtn.setBackground(COLOR_DARK_SLATE);
        nuevoClienteBtn.setForeground(COLOR_TEXT_LIGHT);
        nuevoClienteBtn.setFocusPainted(false);
        nuevoClienteBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        nuevoClienteBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        nuevoClienteBtn.addActionListener(e -> crearNuevoCliente());
        botonesPanel.add(nuevoClienteBtn);
        panel.add(botonesPanel);
        panel.add(Box.createVerticalStrut(15));
        
        // Campo Nombre
        JPanel nombrePanel = crearCampoFormulario("Nombre:", 150);
        nombreField = new JTextField();
        nombreField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        nombreField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        nombreField.setEditable(false);
        ((JPanel) nombrePanel.getComponent(1)).add(nombreField);
        panel.add(nombrePanel);
        panel.add(Box.createVerticalStrut(10));
        
        // Campo Teléfono
        JPanel telefonoPanel = crearCampoFormulario("Teléfono:", 150);
        telefonoField = new JTextField();
        telefonoField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        telefonoField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        telefonoField.setEditable(false);
        ((JPanel) telefonoPanel.getComponent(1)).add(telefonoField);
        panel.add(telefonoPanel);
        panel.add(Box.createVerticalStrut(10));
        
        // Campo Dirección
        JPanel direccionPanel = crearCampoFormulario("Dirección:", 150);
        direccionField = new JTextField();
        direccionField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        direccionField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        direccionField.setEditable(false);
        ((JPanel) direccionPanel.getComponent(1)).add(direccionField);
        panel.add(direccionPanel);
        panel.add(Box.createVerticalStrut(15));
        
        // Información de factura
        JLabel infoTitulo = new JLabel("Información de Factura");
        infoTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        infoTitulo.setForeground(new Color(139, 0, 0));
        infoTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(infoTitulo);
        panel.add(Box.createVerticalStrut(10));
        
        // Fecha
        JPanel fechaPanel = crearCampoFormulario("Fecha:", 150);
        fechaLabel = new JLabel();
        fechaLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        fechaLabel.setForeground(new Color(139, 0, 0));
        ((JPanel) fechaPanel.getComponent(1)).add(fechaLabel);
        panel.add(fechaPanel);
        panel.add(Box.createVerticalStrut(10));
        
        // Número de factura
        JPanel numFacturaPanel = crearCampoFormulario("N° Factura:", 150);
        numFacturaLabel = new JLabel();
        numFacturaLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        numFacturaLabel.setForeground(new Color(139, 0, 0));
        ((JPanel) numFacturaPanel.getComponent(1)).add(numFacturaLabel);
        panel.add(numFacturaPanel);
        panel.add(Box.createVerticalStrut(10));
        
        // Vendedor
        JPanel vendedorPanel = crearCampoFormulario("Vendedor:", 150);
        vendedorLabel = new JLabel();
        vendedorLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        vendedorLabel.setForeground(new Color(139, 0, 0));
        ((JPanel) vendedorPanel.getComponent(1)).add(vendedorLabel);
        panel.add(vendedorPanel);
        
        panel.add(Box.createVerticalGlue());
        
        return panel;
    }
    
    private JPanel crearPanelFactura() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 218, 185)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        panel.setLayout(new BorderLayout(0, 15));
        
        // Título
        JLabel titulo = new JLabel("Productos de la Factura");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        titulo.setForeground(COLOR_GUNMETAL);
        panel.add(titulo, BorderLayout.NORTH);
        
        // Panel para agregar productos
        JPanel agregarPanel = new JPanel();
        agregarPanel.setOpaque(false);
        agregarPanel.setLayout(new BorderLayout(10, 10));
        agregarPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(COLOR_GUNMETAL),
            "Agregar Producto",
            0, 0,
            new Font("SansSerif", Font.BOLD, 14),
            COLOR_GUNMETAL));
        agregarPanel.setPreferredSize(new Dimension(0, 100));
        
        // Panel interno con los controles en la izquierda
        JPanel controlesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        controlesPanel.setOpaque(false);
        
        // Combo de productos
        String[] nombresProductos = new String[productosDisponibles.size()];
        for (int i = 0; i < productosDisponibles.size(); i++) {
            Producto p = productosDisponibles.get(i);
            nombresProductos[i] = p.getNomProducto() + " - $" + p.getPrecioProducto();
        }
        productoCombo = new JComboBox<>(nombresProductos);
        productoCombo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        productoCombo.setPreferredSize(new Dimension(250, 30));
        controlesPanel.add(new JLabel("Producto:"));
        controlesPanel.add(productoCombo);
        
        // Spinner de cantidad
        cantidadSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        cantidadSpinner.setFont(new Font("SansSerif", Font.PLAIN, 14));
        cantidadSpinner.setPreferredSize(new Dimension(80, 30));
        controlesPanel.add(new JLabel("Cantidad:"));
        controlesPanel.add(cantidadSpinner);
        
        agregarPanel.add(controlesPanel, BorderLayout.CENTER);
        
        // Botón agregar en el lado derecho
        agregarProductoBtn = new JButton("Agregar Producto");
        agregarProductoBtn.setBackground(COLOR_TEAL);
        agregarProductoBtn.setForeground(COLOR_TEXT_LIGHT);
        agregarProductoBtn.setFocusPainted(false);
        agregarProductoBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        agregarProductoBtn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        agregarProductoBtn.addActionListener(e -> agregarProducto());
        agregarProductoBtn.setEnabled(!productosDisponibles.isEmpty());
        agregarPanel.add(agregarProductoBtn, BorderLayout.EAST);
        
        panel.add(agregarPanel, BorderLayout.NORTH);
        
        // Tabla de productos
        String[] columnas = {"Producto", "Cantidad", "Precio Unit.", "Subtotal"};
        tableModel = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        productosTable = new JTable(tableModel);
        productosTable.setFont(new Font("SansSerif", Font.PLAIN, 14));
        productosTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        productosTable.getTableHeader().setBackground(COLOR_DARK_SLATE);
        productosTable.getTableHeader().setForeground(COLOR_TEXT_LIGHT);
        productosTable.setRowHeight(25);
        productosTable.setSelectionBackground(COLOR_SLATE);
        
        // Ajustar ancho de columnas
        productosTable.getColumnModel().getColumn(0).setPreferredWidth(200);
        productosTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        productosTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        productosTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        
        JScrollPane scrollPane = new JScrollPane(productosTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(COLOR_GUNMETAL));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Panel de total
        JPanel totalPanel = new JPanel(new BorderLayout());
        totalPanel.setOpaque(false);
        totalPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        JLabel totalTitulo = new JLabel("TOTAL Bs:");
        totalTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        totalTitulo.setForeground(COLOR_GUNMETAL);
        totalLabel = new JLabel("Bs. 0.00");
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        totalLabel.setForeground(COLOR_TEAL);
        totalLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        totalUsdLabel = new JLabel("Ref: $0.00");
        totalUsdLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        totalUsdLabel.setForeground(COLOR_GUNMETAL);
        totalUsdLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        tasaLabel = new JLabel("Tasa Bs/US$: " + String.format("%.2f", ConfiguracionMoneda.getTasaBsPorUsd()));
        tasaLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tasaLabel.setForeground(COLOR_GUNMETAL);
        tasaLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        totalPanel.add(totalTitulo, BorderLayout.WEST);
        JPanel rightTotal = new JPanel(new GridLayout(3,1));
        rightTotal.setOpaque(false);
        rightTotal.add(totalLabel);
        rightTotal.add(totalUsdLabel);
        rightTotal.add(tasaLabel);
        totalPanel.add(rightTotal, BorderLayout.EAST);
        panel.add(totalPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel crearPanelBotones() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        panel.setOpaque(false);
        
        JButton limpiarBtn = new JButton("Limpiar Factura");
        limpiarBtn.setBackground(COLOR_DARK_SLATE);
        limpiarBtn.setForeground(COLOR_TEXT_LIGHT);
        limpiarBtn.setFocusPainted(false);
        limpiarBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        limpiarBtn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        limpiarBtn.addActionListener(e -> limpiarFactura());
        panel.add(limpiarBtn);
        
        JButton generarFacturaBtn = new JButton("Generar Factura");
        generarFacturaBtn.setBackground(COLOR_TEAL);
        generarFacturaBtn.setForeground(COLOR_TEXT_LIGHT);
        generarFacturaBtn.setFocusPainted(false);
        generarFacturaBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        generarFacturaBtn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        generarFacturaBtn.addActionListener(e -> generarFactura());
        panel.add(generarFacturaBtn);
        
        return panel;
    }
    
    private JPanel crearCampoFormulario(String etiqueta, int anchoEtiqueta) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        JLabel label = new JLabel(etiqueta);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        label.setForeground(COLOR_GUNMETAL);
        label.setPreferredSize(new Dimension(anchoEtiqueta, 30));
        panel.add(label, BorderLayout.WEST);
        JPanel campoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        campoPanel.setOpaque(false);
        panel.add(campoPanel, BorderLayout.CENTER);
        return panel;
    }
    
    private void actualizarInformacionFactura() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        fechaLabel.setText(sdf.format(new Date()));
        // Generar nuevo código de factura solo cuando se actualiza la información
        codigoFacturaActual = facturaControlador.generarCodigoFactura();
        numFacturaLabel.setText(codigoFacturaActual);
        vendedorLabel.setText(nombreEmpleado);
    }
    
    private void buscarCliente() {
        String cedula = cedulaField.getText().trim();
        if (cedula.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor ingrese una cédula.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Cliente cliente = clienteControlador.buscarClientePorCedula(cedula);
        if (cliente != null) {
            nombreField.setText(cliente.getNombreCompleto());
            telefonoField.setText(cliente.getTelefono());
            direccionField.setText(cliente.getDireccion());
            JOptionPane.showMessageDialog(this, "Cliente encontrado: " + cliente.getNombreCompleto(), 
                "Éxito", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Cliente no encontrado. Puede crear uno nuevo.", 
                "Cliente no encontrado", JOptionPane.WARNING_MESSAGE);
            limpiarCamposCliente();
        }
    }
    
    private void crearNuevoCliente() {
        String cedula = cedulaField.getText().trim();
        if (cedula.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor ingrese una cédula primero.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Verificar si el cliente ya existe
        if (clienteControlador.buscarClientePorCedula(cedula) != null) {
            JOptionPane.showMessageDialog(this, "Este cliente ya existe. Use 'Buscar Cliente' para cargar sus datos.", 
                "Cliente Existente", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // Solicitar datos del nuevo cliente
        String nombre = JOptionPane.showInputDialog(this, "Ingrese el nombre del cliente:");
        if (nombre == null || nombre.trim().isEmpty()) return;
        
        String apellido = JOptionPane.showInputDialog(this, "Ingrese el apellido del cliente:");
        if (apellido == null || apellido.trim().isEmpty()) return;
        
        String telefono = JOptionPane.showInputDialog(this, "Ingrese el teléfono del cliente:");
        if (telefono == null || telefono.trim().isEmpty()) return;
        
        String direccion = JOptionPane.showInputDialog(this, "Ingrese la dirección del cliente:");
        if (direccion == null || direccion.trim().isEmpty()) return;
        
        Cliente nuevoCliente = new Cliente(cedula, nombre, apellido, telefono, direccion);
        if (clienteControlador.crearCliente(nuevoCliente)) {
            JOptionPane.showMessageDialog(this, "Cliente creado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            nombreField.setText(nuevoCliente.getNombreCompleto());
            telefonoField.setText(nuevoCliente.getTelefono());
            direccionField.setText(nuevoCliente.getDireccion());
        } else {
            JOptionPane.showMessageDialog(this, "Error al crear el cliente. Verifique que la cédula no esté duplicada.", 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void limpiarCamposCliente() {
        nombreField.setText("");
        telefonoField.setText("");
        direccionField.setText("");
    }
    
    private void agregarProducto() {
        int indice = productoCombo.getSelectedIndex();
        if (indice < 0 || indice >= productosDisponibles.size()) {
            JOptionPane.showMessageDialog(this, "Por favor seleccione un producto.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Producto producto = productosDisponibles.get(indice);
        int cantidad = (Integer) cantidadSpinner.getValue();
        
        ProductoFactura pf = new ProductoFactura(
            producto.getCodProducto(),
            producto.getNomProducto(),
            cantidad,
            producto.getPrecioProducto()
        );
        
        productosFactura.add(pf);
        actualizarTabla();
        calcularTotal();
        
        cantidadSpinner.setValue(1);
    }
    
    private void actualizarTabla() {
        tableModel.setRowCount(0);
        for (ProductoFactura pf : productosFactura) {
            Object[] fila = {
                pf.nombre,
                pf.cantidad,
                String.format("$%.2f", pf.precioUnitario),
                String.format("$%.2f", pf.subtotal)
            };
            tableModel.addRow(fila);
        }
    }
    
    private void calcularTotal() {
        double tasa = ConfiguracionMoneda.getTasaBsPorUsd();
        double subtotalUsd = 0;
        for (ProductoFactura pf : productosFactura) {
            subtotalUsd += pf.subtotal;
        }
        double subtotalBs = subtotalUsd * tasa;
        double ivaBs = subtotalBs * 0.16;
        double totalBs = subtotalBs + ivaBs;
        totalLabel.setText(String.format("Bs. %.2f (IVA 16%% incluido)", totalBs));
        totalUsdLabel.setText(String.format("Ref: $%.2f (sub $%.2f)", totalBs / tasa, subtotalUsd));
        tasaLabel.setText("Tasa Bs/US$: " + String.format("%.2f", tasa));
    }
    
    private void limpiarFactura() {
        productosFactura.clear();
        actualizarTabla();
        calcularTotal();
        limpiarCamposCliente();
        cedulaField.setText("");
        actualizarInformacionFactura();
    }
    
    private void generarFactura() {
        // Validar cliente
        String cedula = cedulaField.getText().trim();
        if (cedula.isEmpty() || nombreField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor busque o cree un cliente primero.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Validar productos
        if (productosFactura.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor agregue al menos un producto a la factura.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Obtener código de empleado
        String empCodigo = facturaControlador.obtenerCodigoEmpleadoPorUsuario(usuarioEmpleado);
        if (empCodigo == null) {
            JOptionPane.showMessageDialog(this, "Error al obtener información del empleado. Verifique que haya iniciado sesión con un usuario válido en la tabla empleado.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Usar el código de factura que ya se generó y está mostrado en el label
        // Si por alguna razón no existe, generar uno nuevo
        String codFactura = codigoFacturaActual;
        if (codFactura == null || codFactura.isEmpty()) {
            codFactura = facturaControlador.generarCodigoFactura();
            codigoFacturaActual = codFactura;
            numFacturaLabel.setText(codFactura);
        }
        
        // Crear detalles de factura
        StringBuilder detalles = new StringBuilder();
        for (ProductoFactura pf : productosFactura) {
            detalles.append(pf.cantidad).append("x ").append(pf.nombre).append("; ");
        }
        
        // Calcular total (USD ref y Bs a pagar)
        double tasa = ConfiguracionMoneda.getTasaBsPorUsd();
        double subtotalUsd = 0;
        for (ProductoFactura pf : productosFactura) {
            subtotalUsd += pf.subtotal;
        }
        double subtotalBs = subtotalUsd * tasa;
        double ivaBs = subtotalBs * 0.16;
        double totalBs = subtotalBs + ivaBs;
        
        // Guardar factura
        if (facturaControlador.crearFactura(codFactura, cedula, empCodigo, detalles.toString(), totalBs)) {
            // Guardar detalles
            boolean todosGuardados = true;
            for (ProductoFactura pf : productosFactura) {
                double subtotalLineaBs = pf.subtotal * tasa;
                if (!facturaControlador.crearDetalleFactura(codFactura, pf.codProducto, pf.cantidad, subtotalLineaBs)) {
                    todosGuardados = false;
                }
            }
            
            if (todosGuardados) {
                JOptionPane.showMessageDialog(this, 
                    "Factura generada exitosamente.\nNúmero de factura: " + codFactura + "\nTotal (IVA 16%): Bs. " + String.format("%.2f", totalBs),
                    "Factura Generada", JOptionPane.INFORMATION_MESSAGE);
                
                // Generar imprimible
                String textoFactura = construirFacturaTexto(codFactura, cedula, empCodigo, subtotalBs, ivaBs, totalBs, subtotalUsd, tasa);
                mostrarFacturaImprimible(textoFactura);
                
                limpiarFactura();
            } else {
                JOptionPane.showMessageDialog(this, "Factura creada pero hubo errores al guardar algunos detalles.", 
                    "Advertencia", JOptionPane.WARNING_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Error al generar la factura. Verifique conexión y datos en BD.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String construirFacturaTexto(String codFactura, String cedula, String codEmpleado, double subtotalBs, double ivaBs, double totalBs, double subtotalUsd, double tasa) {
        String fecha = fechaLabel.getText();
        String clienteNombre = nombreField.getText();
        String telefono = telefonoField.getText();
        String direccion = direccionField.getText();
        
        StringBuilder sb = new StringBuilder();
        sb.append(EMPRESA_NOMBRE).append("\n");
        sb.append("RIF: ").append(EMPRESA_RIF).append("\n");
        sb.append(EMPRESA_DIRECCION).append("\n");
        sb.append("------------------------------------------------------------\n");
        sb.append(String.format("FACTURA N°: %-15s FECHA: %s\n", codFactura, fecha));
        sb.append(String.format("CLIENTE: %s\n", clienteNombre));
        sb.append(String.format("CÉDULA/RIF: %s    TEL: %s\n", cedula, telefono));
        sb.append(String.format("DIRECCIÓN: %s\n", direccion));
        sb.append(String.format("VENDEDOR: %s (%s)\n", nombreEmpleado, codEmpleado));
        sb.append("------------------------------------------------------------\n");
        sb.append(String.format("%-4s %-18s %6s %10s %10s\n", "Cant", "Descripción", "%IVA", "P/U", "Total"));
        sb.append("------------------------------------------------------------\n");
        for (ProductoFactura pf : productosFactura) {
            sb.append(String.format("%-4d %-18.18s %6s %10.2f %10.2f\n",
                    pf.cantidad,
                    pf.nombre,
                    "16%",
                    pf.precioUnitario,
                    pf.subtotal * tasa));
        }
        sb.append("------------------------------------------------------------\n");
        sb.append(String.format("%-30s %16s %10.2f\n", "", "SUBTOTAL Bs:", subtotalBs));
        sb.append(String.format("%-30s %16s %10.2f\n", "", "IVA 16% Bs:", ivaBs));
        sb.append(String.format("%-30s %16s %10.2f\n", "", "TOTAL A PAGAR Bs:", totalBs));
        sb.append(String.format("%-30s %16s %10.2f\n", "", "Ref Subtotal USD:", subtotalUsd));
        sb.append(String.format("%-30s %16s %10.2f\n", "", "Tasa Bs/US$:", tasa));
        sb.append("------------------------------------------------------------\n");
        sb.append("Esta factura va sin tachadura ni enmienda.\n");
        return sb.toString();
    }

    private void mostrarFacturaImprimible(String textoFactura) {
        JTextArea area = new JTextArea(textoFactura);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(600, 500));

        int opcion = JOptionPane.showOptionDialog(
            this,
            scroll,
            "Imprimible de factura",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE,
            null,
            new String[]{"Imprimir", "Cerrar"},
            "Imprimir"
        );

        if (opcion == 0) {
            try {
                boolean ok = area.print();
                if (!ok) {
                    JOptionPane.showMessageDialog(this, "La impresión fue cancelada.", "Información", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "No se pudo imprimir la factura: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
