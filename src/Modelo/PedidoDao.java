package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import javax.swing.JOptionPane;

public class PedidoDao {

    Conexion cn = new Conexion();
    Connection con;
    PreparedStatement ps;
    ResultSet rs;

    public int registrarPedido(Pedido pedido) {
        String sql = "INSERT INTO proyecto.order (status, table_id, cash_id, cash_register_id, waiter_id, total) VALUES (?, ?, ?, ?, ?, ?)";
        int generatedId = 0;
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, pedido.getStatus());
            ps.setInt(2, pedido.getTableId());
            ps.setInt(3, pedido.getCashId());
            ps.setInt(4, pedido.getCashRegisterId());
            ps.setInt(5, pedido.getWaiterId());
            ps.setBigDecimal(6, pedido.getTotal());
            ps.executeUpdate();
            ResultSet generatedKeys = ps.getGeneratedKeys();
            if (generatedKeys.next()) {
                generatedId = generatedKeys.getInt(1);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al registrar el pedido: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                System.err.println("Error al cerrar recursos: " + e.getMessage());
            }
        }
        return generatedId;
    }

    // Otros métodos para listar, buscar, actualizar o eliminar pedidos si los necesitas
}