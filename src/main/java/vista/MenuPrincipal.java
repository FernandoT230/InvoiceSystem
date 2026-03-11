package vista;

import javax.swing.*;
import java.awt.*;

public class MenuPrincipal extends JFrame {
    private String nombreEmpleado;
    private String usuarioEmpleado;

    // Paleta de colores
    private static final Color COLOR_SLATE = new Color(0x77, 0x87, 0x8B);
    private static final Color COLOR_DARK_SLATE = new Color(0x30, 0x52, 0x52);
    private static final Color COLOR_GUNMETAL = new Color(0x37, 0x3E, 0x40);
    private static final Color COLOR_TEAL = new Color(0x48, 0x82, 0x86);
    private static final Color COLOR_TEXT_LIGHT = Color.WHITE;

    // Componentes de tasa
    private JTextField tasaField;
    private JLabel tasaLabel;

    public MenuPrincipal(String nombreEmpleado) {
        this(nombreEmpleado, "");
    }

    public MenuPrincipal(String nombreEmpleado, String usuarioEmpleado) {
        this.nombreEmpleado = nombreEmpleado;
        this.usuarioEmpleado = usuarioEmpleado;
        setTitle("El K´tire - Sistema de Gestión");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setResizable(false);

        // Panel lateral (sidebar)
        JPanel sidebar = new JPanel();
        sidebar.setBackground(COLOR_DARK_SLATE);
        sidebar.setPreferredSize(new Dimension(200, getHeight()));
        sidebar.setLayout(new BorderLayout());

        // Logo y título
        JPanel logoPanel = new JPanel();
        logoPanel.setBackground(COLOR_DARK_SLATE);
        logoPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        JLabel ktireLabel = new JLabel("El Ktire");
        ktireLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        ktireLabel.setForeground(COLOR_TEXT_LIGHT);
        logoPanel.add(ktireLabel);
        sidebar.add(logoPanel, BorderLayout.NORTH);

        // Menú de navegación
        JPanel navPanel = new JPanel();
        navPanel.setBackground(COLOR_DARK_SLATE);
        navPanel.setLayout(new GridLayout(6, 1, 0, 10));
        String[] navItems = {"Inicio", "Facturación", "Ventas Totales", "Productos", "Clientes"};
        JButton[] navButtons = new JButton[navItems.length];
        for (int i = 0; i < navItems.length; i++) {
            navButtons[i] = new JButton(navItems[i]);
            navButtons[i].setFocusPainted(false);
            navButtons[i].setBackground(i == 0 ? COLOR_TEAL : COLOR_DARK_SLATE);
            navButtons[i].setForeground(COLOR_TEXT_LIGHT);
            navButtons[i].setFont(new Font("SansSerif", Font.BOLD, 16));
            navButtons[i].setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 10));
            navPanel.add(navButtons[i]);
        }
        sidebar.add(navPanel, BorderLayout.CENTER);

        // Botón cerrar sesión
        JButton cerrarSesionBtn = new JButton("Cerrar Sesión");
        cerrarSesionBtn.setFocusPainted(false);
        cerrarSesionBtn.setBackground(COLOR_DARK_SLATE);
        cerrarSesionBtn.setForeground(COLOR_TEXT_LIGHT);
        cerrarSesionBtn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        cerrarSesionBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 10));
        sidebar.add(cerrarSesionBtn, BorderLayout.SOUTH);

        add(sidebar, BorderLayout.WEST);

        // Panel principal (dashboard)
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(COLOR_SLATE);
        mainPanel.setLayout(new BorderLayout(0, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Panel superior con saludo
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        JLabel saludo = new JLabel("¡Bienvenido/a a El Ktire, " + nombreEmpleado + "!");
        saludo.setFont(new Font("SansSerif", Font.BOLD, 24));
        saludo.setForeground(COLOR_TEXT_LIGHT);
        JLabel descripcion = new JLabel("Gestiona las operaciones de tu pizzería de forma eficiente.");
        descripcion.setFont(new Font("SansSerif", Font.PLAIN, 16));
        descripcion.setForeground(COLOR_TEXT_LIGHT);
        JPanel saludoPanel = new JPanel();
        saludoPanel.setOpaque(false);
        saludoPanel.setLayout(new BoxLayout(saludoPanel, BoxLayout.Y_AXIS));
        saludoPanel.add(saludo);
        saludoPanel.add(descripcion);
        topPanel.add(saludoPanel, BorderLayout.WEST);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Panel de tasa de cambio
        JPanel tasaPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        tasaPanel.setOpaque(false);
        tasaLabel = new JLabel("Tasa Bs/US$: " + String.format("%.2f", ConfiguracionMoneda.getTasaBsPorUsd()));
        tasaLabel.setForeground(COLOR_TEXT_LIGHT);
        tasaField = new JTextField(String.format("%.2f", ConfiguracionMoneda.getTasaBsPorUsd()), 8);
        JButton btnGuardarTasa = new JButton("Guardar tasa");
        btnGuardarTasa.setBackground(COLOR_TEAL);
        btnGuardarTasa.setForeground(COLOR_TEXT_LIGHT);
        btnGuardarTasa.setFocusPainted(false);
        btnGuardarTasa.addActionListener(e -> guardarTasa());
        tasaPanel.add(tasaLabel);
        tasaPanel.add(new JLabel("Editar:"));
        tasaPanel.add(tasaField);
        tasaPanel.add(btnGuardarTasa);
        mainPanel.add(tasaPanel, BorderLayout.SOUTH);

        // Panel central con tarjetas
        JPanel cardsPanel = new JPanel();
        cardsPanel.setOpaque(false);
        cardsPanel.setLayout(new GridLayout(3, 2, 20, 20));

        // Tarjeta: Crear Nueva Factura
        JPanel cardFactura = crearCard("Crear Nueva Factura", "Inicia una nueva transacción y genera una factura para un cliente.", null);
        JButton btnNuevaFactura = new JButton("Nueva Factura");
        btnNuevaFactura.setBackground(COLOR_TEAL);
        btnNuevaFactura.setForeground(COLOR_TEXT_LIGHT);
        btnNuevaFactura.setFocusPainted(false);
        btnNuevaFactura.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnNuevaFactura.addActionListener(e -> {
            this.dispose();
            new Facturacion(nombreEmpleado, usuarioEmpleado).setVisible(true);
        });
        cardFactura.add(btnNuevaFactura, BorderLayout.SOUTH);
        cardsPanel.add(cardFactura);

        // Tarjeta: Ver Ventas Totales
        JPanel cardVentas = crearCard("Ver Ventas Totales", "Revisa los registros de ventas pasadas y analiza el rendimiento.", null);
        JButton btnVerVentas = new JButton("Ver Ventas");
        btnVerVentas.setBackground(COLOR_DARK_SLATE);
        btnVerVentas.setForeground(COLOR_TEXT_LIGHT);
        btnVerVentas.setFocusPainted(false);
        btnVerVentas.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnVerVentas.addActionListener(e -> {
            this.dispose();
            new VentasTotales(nombreEmpleado, usuarioEmpleado).setVisible(true);
        });
        cardVentas.add(btnVerVentas, BorderLayout.SOUTH);
        cardsPanel.add(cardVentas);

        // Tarjeta: Gestionar Productos
        JPanel cardProductos = crearCard("Gestionar Productos", "Visualiza y administra tu catálogo de pizzas y productos, y niveles de stock.", null);
        JButton btnVerProductos = new JButton("Ver Productos");
        btnVerProductos.setBackground(COLOR_DARK_SLATE);
        btnVerProductos.setForeground(COLOR_TEXT_LIGHT);
        btnVerProductos.setFocusPainted(false);
        btnVerProductos.setFont(new Font("SansSerif", Font.BOLD, 14));
        cardProductos.add(btnVerProductos, BorderLayout.SOUTH);
        cardsPanel.add(cardProductos);

        // Tarjeta: Gestión de Inventario
        JPanel cardInventario = crearCard("Gestión de Inventario", "Administra el stock de ingredientes disponibles en el inventario.", null);
        JButton btnVerInventario = new JButton("Ver Inventario");
        btnVerInventario.setBackground(COLOR_DARK_SLATE);
        btnVerInventario.setForeground(COLOR_TEXT_LIGHT);
        btnVerInventario.setFocusPainted(false);
        btnVerInventario.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnVerInventario.addActionListener(e -> {
            this.dispose();
            new GestionInventario(nombreEmpleado, usuarioEmpleado).setVisible(true);
        });
        cardInventario.add(btnVerInventario, BorderLayout.SOUTH);
        cardsPanel.add(cardInventario);

        // Tarjeta: Gestionar Clientes
        JPanel cardClientes = crearCard("Gestionar Clientes", "Accede y actualiza tu base de datos de clientes.", null);
        JButton btnVerClientes = new JButton("Ver Clientes");
        btnVerClientes.setBackground(COLOR_DARK_SLATE);
        btnVerClientes.setForeground(COLOR_TEXT_LIGHT);
        btnVerClientes.setFocusPainted(false);
        btnVerClientes.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnVerClientes.addActionListener(e -> {
            this.dispose();
            new GestionClientes(nombreEmpleado, usuarioEmpleado).setVisible(true);
        });
        cardClientes.add(btnVerClientes, BorderLayout.SOUTH);
        cardsPanel.add(cardClientes);

        mainPanel.add(cardsPanel, BorderLayout.CENTER);
        add(mainPanel, BorderLayout.CENTER);

        // Acción cerrar sesión
        cerrarSesionBtn.addActionListener(e -> {
            this.dispose();
            new Login().setVisible(true);
        });
        // Acción Inicio en menú lateral
        navButtons[0].addActionListener(e -> {
            // Ya estamos en el menú principal, no hacer nada
            // O podríamos recargar la vista si fuera necesario
        });
        // Acción Facturación en menú lateral
        navButtons[1].addActionListener(e -> {
            this.dispose();
            new Facturacion(nombreEmpleado, usuarioEmpleado).setVisible(true);
        });
        // Acción Ventas Totales en menú lateral
        navButtons[2].addActionListener(e -> {
            this.dispose();
            new VentasTotales(nombreEmpleado, usuarioEmpleado).setVisible(true);
        });
        // Acción Productos en menú lateral
        navButtons[3].addActionListener(e -> {
            this.dispose();
            new GestionProductos(nombreEmpleado, usuarioEmpleado).setVisible(true);
        });
        // Acción Clientes en menú lateral
        navButtons[4].addActionListener(e -> {
            this.dispose();
            new GestionClientes(nombreEmpleado, usuarioEmpleado).setVisible(true);
        });
        // Acción Ver Productos en tarjeta
        btnVerProductos.addActionListener(e -> {
            this.dispose();
            new GestionProductos(nombreEmpleado, usuarioEmpleado).setVisible(true);
        });
    }

    // Método para crear tarjetas de dashboard
    private JPanel crearCard(String titulo, String descripcion, Icon icono) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_GUNMETAL),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitulo.setForeground(COLOR_GUNMETAL);
        JLabel lblDesc = new JLabel("<html>" + descripcion + "</html>");
        lblDesc.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblDesc.setForeground(COLOR_GUNMETAL);
        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(lblTitulo);
        textPanel.add(Box.createVerticalStrut(8));
        textPanel.add(lblDesc);
        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    private void guardarTasa() {
        String texto = tasaField.getText().trim().replace(",", ".");
        try {
            double tasa = Double.parseDouble(texto);
            if (tasa <= 0) {
                throw new NumberFormatException("Tasa debe ser mayor a 0");
            }
            ConfiguracionMoneda.setTasaBsPorUsd(tasa);
            tasaLabel.setText("Tasa Bs/US$: " + String.format("%.2f", tasa));
            JOptionPane.showMessageDialog(this, "Tasa actualizada.", "Información", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese una tasa válida (>0).", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
