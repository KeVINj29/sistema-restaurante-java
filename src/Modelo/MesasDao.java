package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class MesasDao {

    Conexion cn = new Conexion();
    Connection con;
    PreparedStatement ps;

    public boolean registrarMesas(int cantidad, int roomId) {
        String sql = "INSERT INTO proyecto.tables (status, room_id) VALUES (?, ?)";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, "Libre"); // Estado inicial de la mesa
            ps.setInt(2, roomId);
            con.setAutoCommit(false); // Iniciar transacción para múltiples inserciones
            for (int i = 0; i < cantidad; i++) {
                ps.addBatch(); // Añadir la inserción al lote
            }
            int[] resultados = ps.executeBatch();
            con.commit(); // Confirmar todas las inserciones si tienen éxito
            return resultados.length == cantidad;
        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback(); // Revertir la transacción en caso de error
                } catch (SQLException ex) {
                    System.err.println("Error al hacer rollback: " + ex.getMessage());
                }
            }
            JOptionPane.showMessageDialog(null, "Error al registrar las mesas: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (con != null) {
                    con.close();
                }
                if (ps != null) {
                    ps.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar conexión o statement: " + e.getMessage());
            }
        }

    }

    public boolean eliminarMesasPorSala(int idSala) {
        String sql = "DELETE FROM proyecto.tables WHERE room_id = ?";
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        try {
            connection = cn.getConnection();
            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, idSala);
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al eliminar las mesas de la sala: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (preparedStatement != null) {
                    preparedStatement.close();
                }
                if (connection != null) {
                    connection.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar recursos: " + e.getMessage());
            }
        }
    }
}
