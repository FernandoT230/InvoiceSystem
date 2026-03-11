package controlador;

import conexion.CConexion;
import modelo.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteControlador {

    public ClienteControlador() {
    }

    public Cliente buscarClientePorCedula(String cedula) {
        String sql = "SELECT cedula, nombre, apellido, telefono, direccion FROM clientes WHERE cedula = ?";
        try (Connection conn = new CConexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cedula);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                            rs.getString("cedula"),
                            rs.getString("nombre"),
                            rs.getString("apellido"),
                            rs.getString("telefono"),
                            rs.getString("direccion")
                    );
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al buscar cliente: " + ex.getMessage());
        }
        return null;
    }

    public boolean crearCliente(Cliente cliente) {
        // Evitar duplicados
        if (buscarClientePorCedula(cliente.getCedula()) != null) {
            return false;
        }

        String sql = "INSERT INTO clientes (cedula, nombre, apellido, telefono, direccion) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = new CConexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getCedula());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getApellido());
            ps.setString(4, cliente.getTelefono());
            ps.setString(5, cliente.getDireccion());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Error al crear cliente: " + ex.getMessage());
            return false;
        }
    }

    public boolean actualizarCliente(Cliente cliente) {
        String sql = "UPDATE clientes SET nombre = ?, apellido = ?, telefono = ?, direccion = ? WHERE cedula = ?";
        try (Connection conn = new CConexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getApellido());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getDireccion());
            ps.setString(5, cliente.getCedula());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Error al actualizar cliente: " + ex.getMessage());
            return false;
        }
    }

    public boolean eliminarCliente(String cedula) {
        String sql = "DELETE FROM clientes WHERE cedula = ?";
        try (Connection conn = new CConexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cedula);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.err.println("Error al eliminar cliente: " + ex.getMessage());
            return false;
        }
    }

    public List<Cliente> listarTodosClientes() {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT cedula, nombre, apellido, telefono, direccion FROM clientes ORDER BY nombre, apellido";
        try (Connection conn = new CConexion().estableceConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(new Cliente(
                        rs.getString("cedula"),
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getString("telefono"),
                        rs.getString("direccion")
                ));
            }
        } catch (SQLException ex) {
            System.err.println("Error al listar clientes: " + ex.getMessage());
        }
        return clientes;
    }
}

