package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class EmpresaDao {

    Conexion cn = new Conexion();
    Connection con;
    PreparedStatement ps;
    ResultSet rs;

    public Empresa obtenerDatosEmpresa() {
        Empresa empresa = null;
        String sql = "SELECT id, name, address, `opening hours`, `closing time`, number_phone FROM branch LIMIT 1";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                empresa = new Empresa();
                empresa.setId(rs.getInt("id"));
                empresa.setNombre(rs.getString("name"));
                empresa.setDireccion(rs.getString("address"));
                empresa.setHorarioEntrada(rs.getString("opening hours"));
                empresa.setHorarioSalida(rs.getString("closing time"));
                empresa.setTelefono(rs.getString("number_phone")); // Recupera el teléfono
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener datos de la empresa: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (con != null) {
                    con.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar conexión: " + e.getMessage());
            }
        }
        return empresa;
    }

    public boolean modificarDatosEmpresa(Empresa empresa) {
        String sql = "UPDATE branch SET name = ?, address = ?, `opening hours` = ?, `closing time` = ?, number_phone = ? WHERE id = ?";

        try (Connection con = cn.getConnection(); // Usando tu instancia de Conexion
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, empresa.getNombre());
            ps.setString(2, empresa.getDireccion());
            ps.setString(3, empresa.getHorarioEntrada());
            ps.setString(4, empresa.getHorarioSalida());
            ps.setString(5, empresa.getTelefono());
            ps.setInt(6, empresa.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al modificar datos de la empresa: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}