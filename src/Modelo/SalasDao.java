package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class SalasDao {

    Conexion cn = new Conexion();
    Connection con;
    PreparedStatement ps;
    ResultSet rs;

    public List<Salas> Listar() {
        List<Salas> listaSalas = new ArrayList<>();
        String sql = "SELECT id, name, n_tables FROM proyecto.rooms";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Salas sala = new Salas();
                sala.setId(rs.getInt("id"));
                sala.setName(rs.getString("name"));
                sala.setN_tables(rs.getInt("n_tables")); // ¡Usa n_tables!
                listaSalas.add(sala);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al listar las salas: " + e.getMessage());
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
        return listaSalas;
    }

    public Salas obtenerPorId(int id) {
        Salas sala = null;
        String sql = "SELECT id, name, n_tables FROM proyecto.rooms WHERE id = ?";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                sala = new Salas();
                sala.setId(rs.getInt("id"));
                sala.setName(rs.getString("name"));
                sala.setN_tables(rs.getInt("n_tables")); // ¡Usa n_tables!
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener la sala: " + e.getMessage());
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
        return sala;
    }

    public boolean crear(Salas sala) {
        String sql = "INSERT INTO proyecto.rooms (name, n_tables) VALUES (?, ?)";
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        try {
            connection = cn.getConnection();
            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setString(1, sala.getName());
            preparedStatement.setInt(2, sala.getN_tables()); // ¡Usa n_tables!
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al crear la sala: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (preparedStatement != null) preparedStatement.close();
                if (connection != null) connection.close();
            } catch (SQLException e) {
                System.err.println("Error al cerrar recursos: " + e.getMessage());
            }
        }
    }

    public boolean actualizar(Salas sala) {
        String sql = "UPDATE proyecto.rooms SET name = ?, n_tables = ? WHERE id = ?";
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        try {
            connection = cn.getConnection();
            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setString(1, sala.getName());
            preparedStatement.setInt(2, sala.getN_tables()); // ¡Usa n_tables!
            preparedStatement.setInt(3, sala.getId());
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al actualizar la sala: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (preparedStatement != null) preparedStatement.close();
                if (connection != null) connection.close();
            } catch (SQLException e) {
                System.err.println("Error al cerrar recursos: " + e.getMessage());
            }
        }
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM proyecto.rooms WHERE id = ?";
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        try {
            connection = cn.getConnection();
            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, id);
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al eliminar la sala: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (preparedStatement != null) preparedStatement.close();
                if (connection != null) connection.close();
            } catch (SQLException e) {
                System.err.println("Error al cerrar recursos: " + e.getMessage());
            }
        }
    }

    public Salas obtenerPorNombre(String nombre) {
        Salas sala = null;
        String sql = "SELECT id, name, n_tables FROM proyecto.rooms WHERE name = ?";
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        try {
            connection = cn.getConnection();
            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setString(1, nombre);
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                sala = new Salas();
                sala.setId(resultSet.getInt("id"));
                sala.setName(resultSet.getString("name"));
                sala.setN_tables(resultSet.getInt("n_tables")); // ¡Usa n_tables!
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener la sala por nombre: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (resultSet != null) {
                    resultSet.close();
                }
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
        return sala;
    }
}