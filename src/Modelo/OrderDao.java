package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class OrderDao {

    Conexion cn = new Conexion();
    Connection con;
    PreparedStatement ps;
    ResultSet rs;

    public int registrarOrden(Order orden) { // El método debe recibir el objeto Order
        String sql = "INSERT INTO proyecto.`order` (`room`, `table`, `cash`, cash_register, waiter, total, Hora, Fecha) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        int generatedId = 0;

        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS); // Inicializar ps aquí
            ps.setString(1, orden.getRoom());
            ps.setInt(2, orden.getTableId());
            ps.setString(3, orden.getCash());
            ps.setString(4, orden.getCashRegister());
            ps.setString(5, orden.getWaiter());
            ps.setBigDecimal(6, orden.getTotal());
            ps.setTime(7, orden.getHora());
            ps.setDate(8, orden.getFecha());
            ps.executeUpdate();

            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                generatedId = rs.getInt(1);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al registrar la orden: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
            } catch (SQLException e) {
                // Ignorar excepción al cerrar
            }
            try {
                if (ps != null) {
                    ps.close();
                }
            } catch (SQLException e) {
                // Ignorar excepción al cerrar
            }
            try {
                if (con != null) {
                    con.close();
                }
            } catch (SQLException e) {
                // Ignorar excepción al cerrar
            }
        }
        return generatedId;
    }

    // En OrderDao.java
    public List<Order> obtenerHistorialOrdenes() {
        List<Order> historial = new ArrayList<>();
        String sql = "SELECT id, `room`, `table`, `cash`, cash_register, waiter, total, Hora, Fecha FROM proyecto.`order`";
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        Conexion cn = new Conexion();

        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();

            while (rs.next()) {
                Order orden = new Order();
                orden.setId(rs.getInt("id"));
                orden.setRoom(rs.getString("room"));
                orden.setTableId(rs.getInt("table"));
                orden.setCash(rs.getString("cash"));
                orden.setCashRegister(rs.getString("cash_register"));
                orden.setWaiter(rs.getString("waiter"));
                orden.setTotal(rs.getBigDecimal("total"));
                orden.setHora(rs.getTime("Hora"));
                orden.setFecha(rs.getDate("Fecha"));
                historial.add(orden);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener el historial de órdenes: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
            } catch (SQLException e) {
            }
            try {
                if (ps != null) {
                    ps.close();
                }
            } catch (SQLException e) {
            }
            try {
                if (con != null) {
                    con.close();
                }
            } catch (SQLException e) {
            }
        }
        return historial;
    }
}