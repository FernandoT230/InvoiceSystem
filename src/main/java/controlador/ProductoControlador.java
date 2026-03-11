package controlador;

import conexion.CConexion;
import modelo.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoControlador {

    public List<Producto> obtenerTodosProductos() {
        List<Producto> productos = new ArrayList<>();
        String sql = "SELECT codProducto, nomProducto, precioProducto FROM productos";
        try (Connection conn = new CConexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                // precioProducto en BD es varchar, lo convertimos a double
                double precio = 0;
                try {
                    precio = Double.parseDouble(rs.getString("precioProducto"));
                } catch (NumberFormatException ignored) { }
                productos.add(new Producto(
                        rs.getString("codProducto"),
                        rs.getString("nomProducto"),
                        precio
                ));
            }
        } catch (SQLException ex) {
            System.err.println("Error al obtener productos: " + ex.getMessage());
        }
        return productos;
    }

    public Producto buscarProductoPorCodigo(String codProducto) {
        String sql = "SELECT codProducto, nomProducto, precioProducto FROM productos WHERE codProducto = ?";
        try (Connection conn = new CConexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codProducto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double precio = 0;
                    try {
                        precio = Double.parseDouble(rs.getString("precioProducto"));
                    } catch (NumberFormatException ignored) { }
                    return new Producto(
                            rs.getString("codProducto"),
                            rs.getString("nomProducto"),
                            precio
                    );
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al buscar producto: " + ex.getMessage());
        }
        return null;
    }

    public boolean crearProducto(String codProducto, String nomProducto, double precioProducto, String tipoProducto, String nomIngrediente) {
        // Verificar si ya existe
        if (buscarProductoPorCodigo(codProducto) != null) {
            return false;
        }

        String sql = "INSERT INTO productos (codProducto, nomProducto, precioProducto, tipoProducto, nomIngrediente) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = new CConexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codProducto);
            ps.setString(2, nomProducto);
            ps.setDouble(3, precioProducto);
            ps.setString(4, tipoProducto);
            ps.setString(5, nomIngrediente);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Error al crear producto: " + ex.getMessage());
            return false;
        }
    }

    public boolean actualizarProducto(String codProducto, String nomProducto, double precioProducto, String tipoProducto, String nomIngrediente) {
        String sql = "UPDATE productos SET nomProducto = ?, precioProducto = ?, tipoProducto = ?, nomIngrediente = ? WHERE codProducto = ?";
        try (Connection conn = new CConexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nomProducto);
            ps.setDouble(2, precioProducto);
            ps.setString(3, tipoProducto);
            ps.setString(4, nomIngrediente);
            ps.setString(5, codProducto);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Error al actualizar producto: " + ex.getMessage());
            return false;
        }
    }

    public boolean eliminarProducto(String codProducto) {
        String sql = "DELETE FROM productos WHERE codProducto = ?";
        try (Connection conn = new CConexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codProducto);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Error al eliminar producto: " + ex.getMessage());
            return false;
        }
    }

    public Object[] obtenerDatosCompletos(String codProducto) {
        String sql = "SELECT codProducto, nomProducto, precioProducto, tipoProducto, nomIngrediente FROM productos WHERE codProducto = ?";
        try (Connection conn = new CConexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codProducto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double precio = 0;
                    try {
                        precio = Double.parseDouble(rs.getString("precioProducto"));
                    } catch (NumberFormatException ignored) { }
                    return new Object[]{
                            rs.getString("codProducto"),
                            rs.getString("nomProducto"),
                            precio,
                            rs.getString("tipoProducto"),
                            rs.getString("nomIngrediente")
                    };
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al obtener datos completos del producto: " + ex.getMessage());
        }
        return null;
    }

    public List<Object[]> obtenerTodosProductosCompletos() {
        List<Object[]> productos = new ArrayList<>();
        String sql = "SELECT codProducto, nomProducto, precioProducto, tipoProducto, nomIngrediente FROM productos ORDER BY codProducto";
        try (Connection conn = new CConexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                double precio = 0;
                try {
                    precio = Double.parseDouble(rs.getString("precioProducto"));
                } catch (NumberFormatException ignored) { }
                productos.add(new Object[]{
                        rs.getString("codProducto"),
                        rs.getString("nomProducto"),
                        precio,
                        rs.getString("tipoProducto"),
                        rs.getString("nomIngrediente")
                });
            }
        } catch (SQLException ex) {
            System.err.println("Error al obtener productos completos: " + ex.getMessage());
        }
        return productos;
    }
}

