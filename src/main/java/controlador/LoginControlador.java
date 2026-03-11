package controlador;

import conexion.CConexion;
import modelo.Empleado;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginControlador {
    public Empleado validarEmpleado(String usuario, String contrasenia) {
        CConexion conexion = new CConexion();
        Connection con = conexion.estableceConexion();
        try {
            String sql = "SELECT * FROM empleado WHERE usuario = ? AND contrasenia = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, usuario);
            ps.setString(2, contrasenia);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Empleado empleado = new Empleado(
                    rs.getString("emp_nombre1"), 
                    rs.getString("emp_cedula"),
                    rs.getString("usuario"),
                    rs.getString("emp_rol")
                );
                rs.close();
                ps.close();
                con.close();
                return empleado;
            }
            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
