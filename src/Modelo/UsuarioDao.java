package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class UsuarioDao {

    Conexion cn = new Conexion();
    Connection con;
    PreparedStatement ps;
    ResultSet rs;

    private void cerrarRecursos(Connection con, PreparedStatement ps, ResultSet rs) {
        try { if (rs != null) rs.close(); } catch (SQLException e) { System.err.println("Error al cerrar ResultSet: " + e.getMessage()); }
        try { if (ps != null) ps.close(); } catch (SQLException e) { System.err.println("Error al cerrar PreparedStatement: " + e.getMessage()); }
        try { if (con != null) con.close(); } catch (SQLException e) { System.err.println("Error al cerrar Connection: " + e.getMessage()); }
    }

    public boolean existeUsuarioConEmpleadoId(int empleadoId) {
        String sql = "SELECT COUNT(*) FROM users WHERE employee_id = ?";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, empleadoId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar existencia por empleado ID: " + e.getMessage());
        } finally {
            cerrarRecursos(con, ps, rs);
        }
        return false;
    }

    public boolean existeUsuarioConNombreUsuario(String nombreUsuario) {
        String sql = "SELECT COUNT(*) FROM users WHERE name_user = ?";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, nombreUsuario);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar existencia por nombre de usuario: " + e.getMessage());
        } finally {
            cerrarRecursos(con, ps, rs);
        }
        return false;
    }

    public boolean RegistrarUsuario(Usuario user) {
        String sql = "INSERT INTO users (employee_id, name_user, password) VALUES (?,?,?)";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, user.getEmpleadoId());
            ps.setString(2, user.getNombreUsuario());
            ps.setString(3, user.getPassword());
            ps.execute();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al registrar usuario: " + e.getMessage());
            return false;
        } finally {
            cerrarRecursos(con, ps, null);
        }
    }

public List<Usuario> ListarUsuarios() {
    List<Usuario> listaUsuarios = new ArrayList<>();
    String sql = "SELECT id, employee_id, name_user, password FROM users";
    try {
        con = cn.getConnection();
        ps = con.prepareStatement(sql);
        rs = ps.executeQuery();
        while (rs.next()) {
            Usuario user = new Usuario();
            user.setId(rs.getInt("id"));
            user.setEmpleadoId(rs.getInt("employee_id"));
            user.setNombreUsuario(rs.getString("name_user"));
            user.setPassword(rs.getString("password"));
            listaUsuarios.add(user);
        }
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(null, "Error al listar usuarios: " + e.getMessage());
    } finally {
        cerrarRecursos(con, ps, rs);
    }
    return listaUsuarios;
}

    public boolean ModificarUsuario(Usuario user) {
        String sql = "UPDATE users SET employee_id = ?, name_user = ?, password = ? WHERE id = ?";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, user.getEmpleadoId());
            ps.setString(2, user.getNombreUsuario());
            ps.setString(3, user.getPassword());
            ps.setInt(4, user.getId());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al modificar usuario: " + e.getMessage());
            return false;
        } finally {
            cerrarRecursos(con, ps, null);
        }
    }

    public boolean EliminarUsuario(int id) {
        String sql = "DELETE FROM users WHERE id = ?";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al eliminar usuario: " + e.getMessage());
            return false;
        } finally {
            cerrarRecursos(con, ps, null);
        }
    }

// Dentro de UsuarioDao

// Dentro de UsuarioDao

    public int obtenerRoleIdPorNombreEmpleado(String nombreEmpleado) {
        int roleId = -1;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        String sql = "SELECT r.id FROM employee e " +
                     "INNER JOIN roles r ON e.role = r.name " +
                     "WHERE e.name = ?"; // Buscamos por el nombre del empleado en la tabla 'employee'

        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, nombreEmpleado);
            rs = ps.executeQuery();
            if (rs.next()) {
                roleId = rs.getInt("id");
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener role_id por nombre de empleado: " + e.getMessage());
        } finally {
            cerrarRecursos(con, ps, rs);
        }
        return roleId;
    }
}