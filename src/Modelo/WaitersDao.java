package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class WaitersDao {

    Conexion cn = new Conexion();
    Connection con;
    PreparedStatement ps;
    ResultSet rs;

    public List<String> listarMeserosNombres() {
        List<String> listaNombres = new ArrayList<>();
        String sql = "SELECT name FROM proyecto.employee WHERE role = 'Mesero'";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                listaNombres.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al listar nombres de meseros: " + e.getMessage());
            e.printStackTrace();
        } finally {
            cerrarRecursos(con, ps, rs);
        }
        return listaNombres;
    }

    public int obtenerIdPorNombre(String nombre) {
        String sql = "SELECT id FROM proyecto.waiters WHERE name = ?";
        int id = -1;
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, nombre);
            rs = ps.executeQuery();
            if (rs.next()) {
                id = rs.getInt("id");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener el ID del mesero: " + e.getMessage());
            e.printStackTrace();
        } finally {
            cerrarRecursos(con, ps, rs);
        }
        return id;
    }

    public boolean RegistrarWaiter(int empleadoId) {
    String sql = "INSERT INTO waiters (employee_id) VALUES (?)";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, empleadoId);
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al registrar waiter: " + e.getMessage());
            return false;
        } finally {
            cerrarRecursos(con, ps, null); // Solo cerramos con y ps aquí
        }
    }
    
    public boolean EliminarWaiter(int idEmpleado) {
    String sql = "DELETE FROM waiters WHERE employee_id = ?";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, idEmpleado);
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al eliminar waiter: " + e.getMessage());
            return false;
        } finally {
            cerrarRecursos(con, ps, null);
        }
    }

    private void cerrarRecursos(Connection con, PreparedStatement ps, ResultSet rs) {
        try {
            if (rs != null) rs.close();
        } catch (SQLException e) {
            System.err.println("Error al cerrar ResultSet: " + e.getMessage());
        }
        try {
            if (ps != null) ps.close();
        } catch (SQLException e) {
            System.err.println("Error al cerrar PreparedStatement: " + e.getMessage());
        }
        try {
            if (con != null) con.close();
        } catch (SQLException e) {
            System.err.println("Error al cerrar Connection: " + e.getMessage());
        }
    }
}