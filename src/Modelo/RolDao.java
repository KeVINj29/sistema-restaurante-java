package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class RolDao {

    Conexion cn = new Conexion();
    Connection con;
    PreparedStatement ps;
    ResultSet rs;

    private void cerrarRecursos(Connection con, PreparedStatement ps, ResultSet rs) {
        try { if (rs != null) rs.close(); } catch (SQLException e) { System.err.println("Error al cerrar ResultSet: " + e.getMessage()); }
        try { if (ps != null) ps.close(); } catch (SQLException e) { System.err.println("Error al cerrar PreparedStatement: " + e.getMessage()); }
        try { if (con != null) con.close(); } catch (SQLException e) { System.err.println("Error al cerrar Connection: " + e.getMessage()); }
    }

    public Rol obtenerRolPorNombre(String nombreRol) {
        Rol rol = null;
        String sql = "SELECT id FROM roles WHERE name = ?";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, nombreRol);
            rs = ps.executeQuery();
            if (rs.next()) {
                rol = new Rol();
                rol.setId(rs.getInt("id"));
                rol.setNombre(nombreRol);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener ID del rol por nombre: " + e.getMessage());
        } finally {
            cerrarRecursos(con, ps, rs);
        }
        return rol;
    }

    public void eliminarPrivilegiosPorRolId(int roleId) {
        String sql = "DELETE FROM privileges WHERE role_id = ?";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, roleId);
            ps.executeUpdate();
            System.out.println("Privilegios eliminados para el rol ID: " + roleId);
        } catch (SQLException e) {
            System.err.println("Error al eliminar privilegios: " + e.getMessage());
        } finally {
            cerrarRecursos(con, ps, null);
        }
    }

    public void guardarPrivilegiosPorRol(Privilegio privilegio) {
        String sql = "INSERT INTO privileges (role_id, `order`, `Sales history`, `company data`, `room configuration`, `product edition`, habilitar_usuarios) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, privilegio.getRoleId());
            ps.setInt(2, privilegio.isOrden() ? 1 : 0);
            ps.setInt(3, privilegio.isHistorialPedidos() ? 1 : 0);
            ps.setInt(4, privilegio.isModificacionDatosEmpresa() ? 1 : 0);
            ps.setInt(5, privilegio.isConfiguracionSalasMesas() ? 1 : 0);
            ps.setInt(6, privilegio.isEdicionProductos() ? 1 : 0);
            ps.setInt(7, privilegio.isHabilitarUsuarios() ? 1 : 0);
            ps.executeUpdate();
            System.out.println("Privilegios guardados para el rol ID: " + privilegio.getRoleId());
        } catch (SQLException e) {
            System.err.println("Error al guardar privilegios: " + e.getMessage());
        } finally {
            cerrarRecursos(con, ps, null);
        }
    }

public Privilegio obtenerPrivilegiosPorRolId(int roleId) {
        Privilegio privilegio = null;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        String sql = "SELECT `order`, `Sales history`, `company data`, `room configuration`, `product edition`, habilitar_usuarios, `employee edition` FROM privileges WHERE role_id = ?";

        try {
            con = cn.getConnection(); // Asumiendo que cn es tu objeto de conexión
            ps = con.prepareStatement(sql);
            ps.setInt(1, roleId);
            rs = ps.executeQuery();

            if (rs.next()) {
                privilegio = new Privilegio();
                privilegio.setRoleId(roleId);

                // --- DEPURACIÓN EXTREMA AQUÍ ---

                // Lectura y asignación para 'order'
                int orderDbValue = rs.getInt("order");
                boolean ordenAsignado = (orderDbValue == 1);
                privilegio.setOrden(ordenAsignado);
                System.out.println("DEBUG DAO - Columna 'order': DB value = " + orderDbValue + ", Asignado a isOrden() = " + ordenAsignado);

                privilegio.setHistorialPedidos(rs.getInt("Sales history") == 1);
                privilegio.setModificacionDatosEmpresa(rs.getInt("company data") == 1);

                // Lectura y asignación para 'room configuration'
                int roomConfigDbValue = rs.getInt("room configuration");
                boolean roomConfigAsignado = (roomConfigDbValue == 1); // Calcula el booleano
                privilegio.setConfiguracionSalasMesas(roomConfigAsignado);
                System.out.println("DEBUG DAO - Columna 'room configuration': DB value = " + roomConfigDbValue + ", Asignado a isConfiguracionSalasMesas() = " + roomConfigAsignado);

                privilegio.setEdicionProductos(rs.getInt("product edition") == 1);
                privilegio.setHabilitarUsuarios(rs.getInt("habilitar_usuarios") == 1);
                privilegio.setEmployeeEdition(rs.getInt("employee edition") == 1);

                // --- FIN DEPURACIÓN EXTREMA ---

            }
        } catch (SQLException e) {
            System.err.println("Error al obtener privilegios por rol ID en DAO: " + e.getMessage());
        } finally {
            // Asegúrate de cerrar los recursos (con, ps, rs)
            if (rs != null) try { rs.close(); } catch (SQLException e) { /* log error */ }
            if (ps != null) try { ps.close(); } catch (SQLException e) { /* log error */ }
            if (con != null) try { con.close(); } catch (SQLException e) { /* log error */ }
        }
        return privilegio;
    }

    public List<Rol> listarRoles() {
        List<Rol> listaRoles = new ArrayList<>();
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        String sql = "SELECT id, name FROM roles WHERE name != 'Administrador'";// Ajusta la consulta según tu tabla

        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Rol rol = new Rol();
                rol.setId(rs.getInt("id"));
                rol.setNombre(rs.getString("name"));
                listaRoles.add(rol);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar roles: " + e.getMessage());
        } finally {
            cerrarRecursos(con, ps, rs);
        }
        return listaRoles;
    }

}