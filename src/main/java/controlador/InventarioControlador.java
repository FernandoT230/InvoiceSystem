package controlador;

import conexion.CConexion;
import modelo.Ingrediente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InventarioControlador {

    public List<Ingrediente> obtenerTodosIngredientes() {
        List<Ingrediente> ingredientes = new ArrayList<>();
        String sql = "SELECT nomIngrediente, stockDisponible FROM contproducto ORDER BY nomIngrediente";
        try (Connection conn = new CConexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ingredientes.add(new Ingrediente(
                        rs.getString("nomIngrediente"),
                        rs.getDouble("stockDisponible")
                ));
            }
        } catch (SQLException ex) {
            System.err.println("Error al obtener ingredientes: " + ex.getMessage());
        }
        return ingredientes;
    }

    public Ingrediente buscarIngrediente(String nomIngrediente) {
        String sql = "SELECT nomIngrediente, stockDisponible FROM contproducto WHERE nomIngrediente = ?";
        try (Connection conn = new CConexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nomIngrediente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Ingrediente(
                            rs.getString("nomIngrediente"),
                            rs.getDouble("stockDisponible")
                    );
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al buscar ingrediente: " + ex.getMessage());
        }
        return null;
    }

    public boolean actualizarStock(String nomIngrediente, double nuevoStock) {
        String sql = "UPDATE contproducto SET stockDisponible = ? WHERE nomIngrediente = ?";
        try (Connection conn = new CConexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, nuevoStock);
            ps.setString(2, nomIngrediente);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Error al actualizar stock: " + ex.getMessage());
            return false;
        }
    }

    public boolean crearIngrediente(String nomIngrediente, double stockInicial) {
        // Verificar si ya existe
        if (buscarIngrediente(nomIngrediente) != null) {
            return false;
        }

        String sql = "INSERT INTO contproducto (nomIngrediente, stockDisponible) VALUES (?, ?)";
        try (Connection conn = new CConexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nomIngrediente);
            ps.setDouble(2, stockInicial);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Error al crear ingrediente: " + ex.getMessage());
            return false;
        }
    }
}

