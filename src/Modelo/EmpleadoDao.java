package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class EmpleadoDao {

    Conexion cn = new Conexion();
    Connection con;
    PreparedStatement ps;
    ResultSet rs;

    public boolean Registrar(Empleado em) {
        String sql = "INSERT INTO employee (name, salary, role, `check-in time`, `departure time`) VALUES (?,?,?,?,?)";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, em.getNombre());
            ps.setInt(2, em.getSalario());
            ps.setString(3, em.getRol());
            ps.setString(4, em.getHorarioEntrada());
            ps.setString(5, em.getHorarioSalida());
            ps.execute();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al registrar empleado: " + e.getMessage());
            return false;
        } finally {
            cerrarRecursos(con, ps, null);
        }
    }

    public List<Empleado> Listar() {
        List<Empleado> listaEmpleados = new ArrayList<>();
        String sql = "SELECT * FROM employee";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Empleado em = new Empleado();
                em.setId(rs.getInt("id"));
                em.setNombre(rs.getString("name"));
                em.setSalario(rs.getInt("salary"));
                em.setRol(rs.getString("role"));
                em.setHorarioEntrada(rs.getString("check-in time"));
                em.setHorarioSalida(rs.getString("departure time"));
                listaEmpleados.add(em);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al listar empleados: " + e.getMessage());
        } finally {
            cerrarRecursos(con, ps, rs);
        }
        return listaEmpleados;
    }

    public boolean Eliminar(int id) {
        String sql = "DELETE FROM employee WHERE id = ?";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ps.execute();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al eliminar empleado: " + e.getMessage());
            return false;
        } finally {
            cerrarRecursos(con, ps, null);
        }
    }

    public int obtenerUltimoIdRegistrado() {
        String sql = "SELECT MAX(id) FROM employee";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener el último ID de empleado: " + e.getMessage());
        } finally {
            cerrarRecursos(con, ps, rs);
        }
        return -1; // O algún valor que indique un error
    }

    public boolean existeEmpleadoConNombre(String nombre) {
        String sql = "SELECT COUNT(*) FROM employee WHERE name = ?";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, nombre);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0; // Devuelve true si la cuenta es mayor que 0
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar la existencia del empleado por nombre: " + e.getMessage());
        } finally {
            cerrarRecursos(con, ps, rs);
        }
        return false; // En caso de error o si no se encuentra ningún empleado con ese nombre
    }
 public boolean modificarEmpleado(Empleado empleado) {
        String sql = "UPDATE employee SET name=?, salary=?, role=?, `check-in time`=?, `departure time`=? WHERE id=?";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, empleado.getNombre());
            ps.setInt(2, empleado.getSalario());
            ps.setString(3, empleado.getRol());
            ps.setString(4, empleado.getHorarioEntrada());
            ps.setString(5, empleado.getHorarioSalida());
            ps.setInt(6, empleado.getId());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al modificar empleado: " + e.getMessage());
            return false;
        } finally {
            cerrarRecursos(con, ps, null);
        }
    }
 
 public String obtenerRolEmpleadoPorId(int idEmpleado) {
        String sql = "SELECT role FROM employee WHERE id = ?";
        String rol = null;
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, idEmpleado);
            rs = ps.executeQuery();
            if (rs.next()) {
                rol = rs.getString("role");
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener el rol del empleado: " + e.getMessage());
        } finally {
            cerrarRecursos(con, ps, rs);
        }
        return rol;
    }

    public List<String> ListarNombresEmpleados() {
        List<String> nombresEmpleados = new ArrayList<>();
        String sql = "SELECT name FROM employee";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                nombresEmpleados.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al listar nombres de empleados: " + e.getMessage());
        } finally {
            cerrarRecursos(con, ps, rs);
        }
        return nombresEmpleados;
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

// Dentro de tu clase EmpleadoDao.java
public String obtenerNombreEmpleadoPorId(int empleadoId) {
    String sql = "SELECT name FROM employee WHERE id = ?";
    String nombreEmpleado = null;
    try {
        con = cn.getConnection();
        ps = con.prepareStatement(sql);
        ps.setInt(1, empleadoId);
        rs = ps.executeQuery();
        if (rs.next()) {
            nombreEmpleado = rs.getString("name");
        }
    } catch (SQLException e) {
        System.err.println("Error al obtener nombre del empleado por ID: " + e.getMessage());
    } finally {
        cerrarRecursos(con, ps, rs);
    }
    return nombreEmpleado;
}
public int obtenerIdEmpleadoPorNombre(String nombreEmpleado) {
    int empleadoId = -1;
    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;
    try {
        con = cn.getConnection(); // Suponiendo que tienes tu clase Conexion 'cn'
        String sql = "SELECT id FROM employee WHERE name = ?";
        ps = con.prepareStatement(sql);
        ps.setString(1, nombreEmpleado);
        rs = ps.executeQuery();
        if (rs.next()) {
            empleadoId = rs.getInt("id");
        }
    } catch (SQLException e) {
        System.err.println("Error al obtener ID del empleado por nombre: " + e.getMessage());
    } finally {
        cerrarRecursos(con, ps, rs); // Recuerda cerrar tus recursos
    }
    return empleadoId;
}
}