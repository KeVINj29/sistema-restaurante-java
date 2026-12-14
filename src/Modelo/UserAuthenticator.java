// Clase UserAuthenticator.java
package Modelo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserAuthenticator {

    private int id;
    private String nombre;
    private String pass;
    private String rol;

    public UserAuthenticator() {
    }

    public UserAuthenticator(int id, String nombre, String pass, String rol) {
        this.id = id;
        this.nombre = nombre;
        this.pass = pass;
        this.rol = rol;
    }

    // Getters y setters (sin cambios)

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getPass() {
        return pass;
    }

    public void setPass(String pass) {
        this.pass = pass;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    // Método para la lógica de inicio de sesión (modificado para buscar por name_user)
    public UserAuthenticator authenticateUser(String username, String password) { // Cambia el parámetro a String username
        UserAuthenticator user = null;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = new Conexion().getConnection();
            if (con == null) {
                return null;
            }
            String sql = """
                    SELECT u.id AS user_id, e.name, u.password, e.role AS employee_role
                    FROM users u
                    INNER JOIN employee e ON u.employee_id = e.id
                    WHERE u.name_user = ? AND u.password = ?
                    """;
            ps = con.prepareStatement(sql);
            ps.setString(1, username); // Usa el nombre de usuario como criterio
            ps.setString(2, password);
            rs = ps.executeQuery();

            if (rs.next()) {
                user = new UserAuthenticator(
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("password"),
                        rs.getString("employee_role")
                );
            }

        } catch (SQLException e) {
            System.err.println("Error de SQL: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return user;
    }
}