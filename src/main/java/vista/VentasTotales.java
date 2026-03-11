package vista;

import controlador.FacturaControlador;
import modelo.FacturaCompleta;
import modelo.FacturaResumen;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class VentasTotales extends JFrame {
    private final String nombreEmpleado;
    private final String usuarioEmpleado;

    // Paleta reutilizada
    private static final Color COLOR_SLATE = new Color(0x77, 0x87, 0x8B);
    private static final Color COLOR_DARK_SLATE = new Color(0x30, 0x52, 0x52);
    private static final Color COLOR_GUNMETAL = new Color(0x37, 0x3E, 0x40);
    private static final Color COLOR_TEAL = new Color(0x48, 0x82, 0x86);
    private static final Color COLOR_TEXT_LIGHT = Color.WHITE;

    private final FacturaControlador facturaControlador;

    private JSpinner desdeSpinner;
    private JSpinner hastaSpinner;
    private JTextField codigoField;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private final SimpleDateFormat sdfFecha = new SimpleDateFormat("yyyy-MM-dd");
    private final SimpleDateFormat sdfFechaHora = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private JButton btnVolver;

    public VentasTotales(String nombreEmpleado, String usuarioEmpleado) {
        this.nombreEmpleado = nombreEmpleado;
        this.usuarioEmpleado = usuarioEmpleado;
        this.facturaControlador = new FacturaControlador();

        setTitle("Ventas Totales");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        initUI();
        cargarDatos();
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout(0, 10));
        main.setBackground(COLOR_SLATE);
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top filtros
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filtros.setOpaque(false);

        desdeSpinner = crearSpinnerFecha();
        hastaSpinner = crearSpinnerFecha();
        filtros.add(crearLabel("Desde:"));
        filtros.add(desdeSpinner);
        filtros.add(crearLabel("Hasta:"));
        filtros.add(hastaSpinner);

        filtros.add(crearLabel("Factura:"));
        codigoField = new JTextField(10);
        filtros.add(codigoField);

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.setBackground(COLOR_TEAL);
        btnBuscar.setForeground(COLOR_TEXT_LIGHT);
        btnBuscar.setFocusPainted(false);
        btnBuscar.addActionListener(e -> cargarDatos());
        filtros.add(btnBuscar);

        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.setBackground(COLOR_DARK_SLATE);
        btnLimpiar.setForeground(COLOR_TEXT_LIGHT);
        btnLimpiar.setFocusPainted(false);
        btnLimpiar.addActionListener(e -> limpiarFiltros());
        filtros.add(btnLimpiar);

        main.add(filtros, BorderLayout.NORTH);

        // Tabla
        String[] columnas = {"Código", "Cliente", "Empleado", "Total", "Fecha"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        tabla.setRowHeight(24);
        tabla.getTableHeader().setBackground(COLOR_DARK_SLATE);
        tabla.getTableHeader().setForeground(COLOR_TEXT_LIGHT);
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        tabla.setSelectionBackground(COLOR_SLATE);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_GUNMETAL));
        main.add(scroll, BorderLayout.CENTER);

        // Botón ver
        JButton btnVer = new JButton("Ver factura");
        btnVer.setBackground(COLOR_TEAL);
        btnVer.setForeground(COLOR_TEXT_LIGHT);
        btnVer.setFocusPainted(false);
        btnVer.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnVer.addActionListener(e -> verFacturaSeleccionada());
        btnVolver = new JButton("Volver");
        btnVolver.setBackground(COLOR_DARK_SLATE);
        btnVolver.setForeground(COLOR_TEXT_LIGHT);
        btnVolver.setFocusPainted(false);
        btnVolver.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnVolver.addActionListener(e -> {
            this.dispose();
            new MenuPrincipal(nombreEmpleado, usuarioEmpleado).setVisible(true);
        });
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.add(btnVolver);
        bottom.add(btnVer);
        main.add(bottom, BorderLayout.SOUTH);

        add(main);
    }

    private JLabel crearLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(COLOR_TEXT_LIGHT);
        return lbl;
    }

    private JSpinner crearSpinnerFecha() {
        SpinnerDateModel model = new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH);
        JSpinner spinner = new JSpinner(model);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "yyyy-MM-dd");
        spinner.setEditor(editor);
        spinner.setPreferredSize(new Dimension(110, 28));
        return spinner;
    }

    private void limpiarFiltros() {
        desdeSpinner.setValue(new Date());
        hastaSpinner.setValue(new Date());
        codigoField.setText("");
        cargarDatos();
    }

    private void cargarDatos() {
        modeloTabla.setRowCount(0);
        Date desde = (Date) desdeSpinner.getValue();
        Date hasta = (Date) hastaSpinner.getValue();
        String codigo = codigoField.getText().trim();

        List<FacturaResumen> facturas = facturaControlador.listarFacturas(desde, hasta, codigo);
        for (FacturaResumen f : facturas) {
            modeloTabla.addRow(new Object[]{
                    f.getCodFactura(),
                    f.getClienteNombre() == null ? "" : f.getClienteNombre(),
                    f.getEmpleadoCodigo(),
                    String.format("$%.2f", f.getTotal()),
                    sdfFechaHora.format(f.getFecha())
            });
        }
        if (facturas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No se encontraron facturas con esos filtros.", "Información", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void verFacturaSeleccionada() {
        int row = tabla.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una factura.", "Información", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String cod = tabla.getValueAt(row, 0).toString();
        FacturaCompleta factura = facturaControlador.obtenerFactura(cod);
        if (factura == null) {
            JOptionPane.showMessageDialog(this, "No se pudo cargar la factura.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String texto = construirTextoFactura(factura);
        JTextArea area = new JTextArea(texto);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(600, 500));
        JOptionPane.showMessageDialog(this, scroll, "Factura " + cod, JOptionPane.PLAIN_MESSAGE);
    }

    private String construirTextoFactura(FacturaCompleta f) {
        StringBuilder sb = new StringBuilder();
        sb.append("FACTURA ").append(f.getCodFactura()).append("\n");
        sb.append("Fecha: ").append(sdfFechaHora.format(f.getFecha())).append("\n");
        sb.append("Cliente: ").append(f.getClienteNombre()).append("  (").append(f.getClienteCedula()).append(")\n");
        sb.append("Tel: ").append(f.getClienteTelefono()).append("  Dir: ").append(f.getClienteDireccion()).append("\n");
        sb.append("Empleado: ").append(f.getEmpleadoCodigo()).append("\n");
        sb.append("------------------------------------------------------------\n");
        sb.append(String.format("%-6s %-12s %-8s %-8s\n", "Cant", "Prod", "P/U", "Total"));
        for (var d : f.getDetalles()) {
            sb.append(String.format("%-6d %-12s %-8.2f %-8.2f\n", d.getCantidad(), d.getCodProducto(), d.getPrecio() / d.getCantidad(), d.getPrecio()));
        }
        sb.append("------------------------------------------------------------\n");
        sb.append(String.format("TOTAL: %.2f\n", f.getTotal()));
        return sb.toString();
    }
}




