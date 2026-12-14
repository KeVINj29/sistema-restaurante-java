package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class CashDao {

    Conexion cn = new Conexion();
    Connection con;
    PreparedStatement ps;
    ResultSet rs;

    public List<CashRegister> listarCajas() {
        List<CashRegister> listaCajas = new ArrayList<>();
        String sql = "SELECT id FROM proyecto.cash_register";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                CashRegister caja = new CashRegister();
                caja.setId(rs.getInt("id"));
                listaCajas.add(caja);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al listar cajas: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                System.err.println("Error al cerrar recursos: " + e.getMessage());
            }
        }
        return listaCajas;
    }
}