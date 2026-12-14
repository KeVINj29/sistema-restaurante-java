package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class OrderDetailDao {

    Conexion cn = new Conexion();
    Connection con;
    PreparedStatement ps;
    ResultSet rs;

    private void cerrarRecursos(Connection con, PreparedStatement ps, ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            if (con != null) con.close();
        } catch (SQLException e) {
            System.err.println("Error al cerrar recursos: " + e.getMessage());
        }
    }

    public boolean registrarDetalle(OrderDetail detalle) {
        String sql = "INSERT INTO proyecto.order_details (products_id, prices, quantity, subtotal, table_id, room_id) VALUES (?, ?, ?, ?, ?, ?)";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, detalle.getProductsId());
            ps.setBigDecimal(2, detalle.getPrices());
            ps.setInt(3, detalle.getQuantity());
            ps.setBigDecimal(4, detalle.getSubtotal());
            ps.setInt(5, detalle.getTableId());
            ps.setInt(6, detalle.getRoomId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al registrar el detalle del pedido: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            cerrarRecursos(con, ps, null);
        }
    }

    public List<OrderDetail> obtenerDetallesPorMesa(int tableId) {
        List<OrderDetail> listaDetalles = new ArrayList<>();
        String sql = "SELECT products_id, prices, quantity, subtotal, room_id FROM proyecto.order_details WHERE table_id = ?";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, tableId);
            rs = ps.executeQuery();
            while (rs.next()) {
                OrderDetail detalle = new OrderDetail();
                detalle.setProductsId(rs.getInt("products_id"));
                detalle.setPrices(rs.getBigDecimal("prices"));
                detalle.setQuantity(rs.getInt("quantity"));
                detalle.setSubtotal(rs.getBigDecimal("subtotal"));
                detalle.setTableId(tableId);
                detalle.setRoomId(rs.getInt("room_id"));
                listaDetalles.add(detalle);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener detalles por mesa: " + e.getMessage());
            e.printStackTrace();
        } finally {
            cerrarRecursos(con, ps, rs);
        }
        return listaDetalles;
    }

    public List<OrderDetail> obtenerDetallesPendientesPorMesaYSala(int mesaId, int salaId) {
        List<OrderDetail> listaDetalles = new ArrayList<>();
        String sql = "SELECT od.products_id, od.quantity, od.prices, od.subtotal "
                    + "FROM proyecto.order_details od "
                    + "WHERE od.table_id = ? AND od.room_id = ?";
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        Conexion cn = new Conexion();

        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, mesaId);
            ps.setInt(2, salaId);
            rs = ps.executeQuery();
            while (rs.next()) {
                OrderDetail detalle = new OrderDetail();
                detalle.setProductsId(rs.getInt("products_id"));
                detalle.setQuantity(rs.getInt("quantity"));
                detalle.setPrices(rs.getBigDecimal("prices"));
                detalle.setSubtotal(rs.getBigDecimal("subtotal"));
                listaDetalles.add(detalle);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener pedidos por mesa y sala: " + e.getMessage());
            e.printStackTrace();
        } finally {
            cerrarRecursos(con, ps, rs);
        }
        return listaDetalles;
    }

    public boolean existenDetallesPedido(int tableId, int roomId) {
        String sql = "SELECT COUNT(*) FROM proyecto.order_details WHERE table_id = ? AND room_id = ?";
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        Conexion cn = new Conexion();
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, tableId);
            ps.setInt(2, roomId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al verificar la existencia de detalles del pedido: " + e.getMessage());
            e.printStackTrace();
        } finally {
            cerrarRecursos(con, ps, rs);
        }
        return false;
    }

    public boolean eliminarDetallesPorMesaYSala(int tableId, int roomId) {
        String sql = "DELETE FROM proyecto.order_details WHERE table_id = ? AND room_id = ?";
        Connection con = null;
        PreparedStatement ps = null;
        Conexion cn = new Conexion();
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, tableId);
            ps.setInt(2, roomId);
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al eliminar los detalles del pedido: " + e.getMessage());
            e.printStackTrace();
        } finally {
            cerrarRecursos(con, ps, null);
        }
        return false;
    }

    public boolean eliminarDetallesPorMesa(int tableId) {
        String sql = "DELETE FROM proyecto.order_details WHERE table_id = ?";
        Connection con = null;
        PreparedStatement ps = null;
        Conexion cn = new Conexion();
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, tableId);
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al eliminar los detalles del pedido: " + e.getMessage());
            e.printStackTrace();
        } finally {
            cerrarRecursos(con, ps, null);
        }
        return false;
    }

    public List<OrderDetail> obtenerDetallesPedidoPorMesaYSala(int tableId, int roomId) {
        List<OrderDetail> detalles = new ArrayList<>();
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        String sql = "SELECT product_id, quantity, prices FROM proyecto.order_details WHERE table_id = ? AND room_id = ?";

        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, tableId);
            ps.setInt(2, roomId);
            rs = ps.executeQuery();

            while (rs.next()) {
                OrderDetail detalle = new OrderDetail();
                detalle.setProductsId(rs.getInt("product_id"));
                detalle.setQuantity(rs.getInt("quantity"));
                detalle.setPrices(rs.getBigDecimal("prices"));
                detalle.setTableId(tableId);
                detalle.setRoomId(roomId);
                detalles.add(detalle);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener detalles del pedido por mesa y sala: " + e.getMessage());
        } finally {
            cerrarRecursos(con, ps, rs);
        }
        return detalles;
    }
    // Otros métodos para listar detalles de un pedido específico si los necesitas
}