package controlador;

import conexion.CConexion;
import modelo.DetalleFactura;
import modelo.FacturaCompleta;
import modelo.FacturaResumen;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class FacturaControlador {

    public String generarCodigoFactura() {
        String ultimo = null;
        // Obtener todos los códigos y encontrar el máximo numéricamente
        String sql = "SELECT codFactura FROM factura";
        try (Connection conn = new CConexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int maxNum = 0;
            while (rs.next()) {
                String cod = rs.getString(1);
                String numeros = cod.replaceAll("\\D", "");
                try {
                    int num = Integer.parseInt(numeros);
                    if (num > maxNum) {
                        maxNum = num;
                        ultimo = cod;
                    }
                } catch (NumberFormatException ignored) {
                    // Ignorar códigos que no tengan formato numérico
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al obtener último código de factura: " + ex.getMessage());
        }

        int siguiente = 1;
        if (ultimo != null) {
            String numeros = ultimo.replaceAll("\\D", "");
            try {
                siguiente = Integer.parseInt(numeros) + 1;
            } catch (NumberFormatException ignored) {
                siguiente = 1;
            }
        }
        return String.format("F%06d", siguiente);
    }

    public String obtenerCodigoEmpleadoPorUsuario(String usuario) {
        if (usuario == null || usuario.isBlank()) return null;
        String sql = "SELECT emp_codigo FROM empleado WHERE usuario = ? LIMIT 1";
        try (Connection conn = new CConexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, usuario.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("emp_codigo");
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al obtener código de empleado: " + ex.getMessage());
        }

        // Fallback: permitir que el usuario coincida ya con el código
        String sqlCodigo = "SELECT emp_codigo FROM empleado WHERE emp_codigo = ? LIMIT 1";
        try (Connection conn = new CConexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sqlCodigo)) {
            ps.setString(1, usuario.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("emp_codigo");
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error en fallback de código de empleado: " + ex.getMessage());
        }
        return null;
    }

    public boolean crearFactura(String codFactura, String cedulaCliente, String codEmpleado, String detalles, double total) {
        String sql = "INSERT INTO factura (codFactura, cl_cedula, emp_codigo, detalles, precioTotal, fecha) VALUES (?, ?, ?, ?, ?, NOW())";
        try (Connection conn = new CConexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codFactura);
            ps.setString(2, cedulaCliente);
            ps.setString(3, codEmpleado);
            ps.setString(4, detalles);
            ps.setDouble(5, total);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Error al crear factura: " + ex.getMessage());
            return false;
        }
    }

    public boolean crearDetalleFactura(String codFactura, String codProducto, int cantidad, double subtotal) {
        String sql = "INSERT INTO detalles (codFactura, codProducto, cantidad, precio) VALUES (?, ?, ?, ?)";
        try (Connection conn = new CConexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codFactura);
            ps.setString(2, codProducto);
            ps.setInt(3, cantidad);
            ps.setString(4, String.format("%.2f", subtotal)); // columna es varchar(6)
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Error al crear detalle de factura: " + ex.getMessage());
            return false;
        }
    }

    public List<FacturaResumen> listarFacturas(Date desde, Date hasta, String codigo) {
        List<FacturaResumen> lista = new ArrayList<>();
        StringBuilder sb = new StringBuilder("SELECT f.codFactura, f.cl_cedula, CONCAT(c.nombre,' ',c.apellido) AS cliente, ");
        sb.append("f.emp_codigo, f.detalles, f.precioTotal, f.fecha ");
        sb.append("FROM factura f ");
        sb.append("LEFT JOIN clientes c ON c.cedula = f.cl_cedula ");
        sb.append("WHERE 1=1 ");
        if (desde != null) sb.append("AND DATE(f.fecha) >= ? ");
        if (hasta != null) sb.append("AND DATE(f.fecha) <= ? ");
        if (codigo != null && !codigo.isBlank()) sb.append("AND f.codFactura LIKE ? ");
        sb.append("ORDER BY f.fecha DESC");

        try (Connection conn = new CConexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            int idx = 1;
            if (desde != null) ps.setDate(idx++, new java.sql.Date(desde.getTime()));
            if (hasta != null) ps.setDate(idx++, new java.sql.Date(hasta.getTime()));
            if (codigo != null && !codigo.isBlank()) ps.setString(idx, "%" + codigo + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new FacturaResumen(
                            rs.getString("codFactura"),
                            rs.getString("cl_cedula"),
                            rs.getString("cliente"),
                            rs.getString("emp_codigo"),
                            rs.getString("detalles"),
                            rs.getDouble("precioTotal"),
                            rs.getTimestamp("fecha")
                    ));
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al listar facturas: " + ex.getMessage());
        }
        return lista;
    }

    public FacturaCompleta obtenerFactura(String codFactura) {
        String sql = "SELECT f.codFactura, f.cl_cedula, COALESCE(CONCAT(c.nombre,' ',c.apellido),'') AS cliente, " +
                "COALESCE(c.telefono,'') AS telefono, COALESCE(c.direccion,'') AS direccion, " +
                "f.emp_codigo, f.detalles, f.precioTotal, f.fecha " +
                "FROM factura f LEFT JOIN clientes c ON c.cedula = f.cl_cedula WHERE f.codFactura = ? LIMIT 1";
        try (Connection conn = new CConexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codFactura);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;

                List<DetalleFactura> detalles = obtenerDetalles(conn, codFactura);

                return new FacturaCompleta(
                        rs.getString("codFactura"),
                        rs.getString("cl_cedula"),
                        rs.getString("cliente"),
                        rs.getString("telefono"),
                        rs.getString("direccion"),
                        rs.getString("emp_codigo"),
                        rs.getString("detalles"),
                        rs.getDouble("precioTotal"),
                        rs.getTimestamp("fecha"),
                        detalles
                );
            }
        } catch (SQLException ex) {
            System.err.println("Error al obtener factura: " + ex.getMessage());
        }
        return null;
    }

    private List<DetalleFactura> obtenerDetalles(Connection conn, String codFactura) throws SQLException {
        List<DetalleFactura> detalles = new ArrayList<>();
        String sql = "SELECT codProducto, cantidad, precio FROM detalles WHERE codFactura = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codFactura);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    detalles.add(new DetalleFactura(
                            rs.getString("codProducto"),
                            rs.getInt("cantidad"),
                            rs.getDouble("precio")
                    ));
                }
            }
        }
        return detalles;
    }
}

