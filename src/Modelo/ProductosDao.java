package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class ProductosDao {

    Conexion cn = new Conexion();
    Connection con;
    PreparedStatement ps;
    ResultSet rs;

    public List<Object[]> listarProductosParaMenu() {
        List<Object[]> listaProductos = new ArrayList<>();
        String sql = "SELECT id, name, price FROM proyecto.products";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Object[] producto = new Object[3];
                producto[0] = rs.getInt("id");
                producto[1] = rs.getString("name");
                producto[2] = rs.getDouble("price");
                listaProductos.add(producto);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al listar productos para el menú: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
                if (con != null) {
                    con.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar recursos: " + e.getMessage());
            }
        }
        return listaProductos;
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM proyecto.products WHERE id = ?";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al eliminar el producto: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (ps != null) {
                    ps.close();
                }
                if (con != null) {
                    con.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar recursos: " + e.getMessage());
            }
        }
    }

    public boolean modificar(Modelo.Productos producto) {
        String sql = "UPDATE proyecto.products SET name = ?, price = ? WHERE id = ?";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, producto.getName());
            ps.setDouble(2, producto.getPrice());
            ps.setInt(3, producto.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al modificar el producto: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (ps != null) {
                    ps.close();
                }
                if (con != null) {
                    con.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar recursos: " + e.getMessage());
            }
        }
    }

    public boolean registrar(Modelo.Productos producto) {
        String sql = "INSERT INTO proyecto.products (name, price) VALUES (?, ?)";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setString(1, producto.getName());
            ps.setDouble(2, producto.getPrice());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al registrar el producto: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (ps != null) {
                    ps.close();
                }
                if (con != null) {
                    con.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar recursos: " + e.getMessage());
            }
        }
    }

    public List<Modelo.Productos> Listar(String filtro) {
        List<Modelo.Productos> lista = new ArrayList<>();
        String sql = "SELECT id, name, price FROM proyecto.products";
        if (filtro != null && !filtro.isEmpty()) {
            sql += " WHERE name LIKE ?";
        }
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            if (filtro != null && !filtro.isEmpty()) {
                ps.setString(1, "%" + filtro + "%");
            }
            rs = ps.executeQuery();
            while (rs.next()) {
                Modelo.Productos prod = new Modelo.Productos();
                prod.setId(rs.getInt("id"));
                prod.setName(rs.getString("name"));
                prod.setPrice(rs.getDouble("price"));
                lista.add(prod);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al listar productos: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
                if (con != null) {
                    con.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar recursos: " + e.getMessage());
            }
        }
        return lista;
    }

    public boolean existeProductoConNombre(String nombre) {
        String sql = "SELECT COUNT(*) FROM proyecto.products WHERE name = ?";
        Connection con = null; // Inicializar con null
        PreparedStatement pst = null; // Inicializar con null
        ResultSet rs = null; // Inicializar con null
        try {
            con = cn.getConnection(); // Utilizar la instancia de Conexion 'cn'
            pst = con.prepareStatement(sql);
            pst.setString(1, nombre);
            rs = pst.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0; // Devuelve true si la cuenta es mayor que 0
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al verificar la existencia del producto: " + e.getMessage());
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (pst != null) {
                    pst.close();
                }
                if (con != null) {
                    con.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar recursos: " + e.getMessage());
            }
        }
        return false; // Si ocurre un error o no se encuentra el producto
    }

    public Productos obtenerProductoPorId(int id) {
        Productos producto = null;
        String sql = "SELECT id, name, price FROM proyecto.products WHERE id = ?";
        try {
            con = cn.getConnection();
            ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                producto = new Productos();
                producto.setId(rs.getInt("id"));
                producto.setName(rs.getString("name"));
                producto.setPrice(rs.getDouble("price"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener el producto por ID: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
                if (con != null) {
                    con.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar recursos: " + e.getMessage());
            }
        }
        return producto;
    }
}
