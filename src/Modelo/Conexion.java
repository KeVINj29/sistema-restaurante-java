    /*
     * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
     * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
     */
    package Modelo;

    import java.sql.Connection;
    import java.sql.DriverManager;
    import java.sql.SQLException;
    import javax.swing.JOptionPane;

    /**
     *
     * @author ramir
     */
    public class Conexion {

        Connection con;

        public Connection getConnection() {
        try {
            String myBD = System.getenv("RESTAURANT_DB_URL");
            if (myBD == null || myBD.isBlank()) {
                myBD = "jdbc:mysql://localhost:3306/proyecto";
            }
            String user = System.getenv("RESTAURANT_DB_USER");
            if (user == null || user.isBlank()) {
                user = "root";
            }
            String pass = System.getenv("RESTAURANT_DB_PASSWORD");
            if (pass == null) {
                pass = "";
            }
            con = DriverManager.getConnection(myBD, user, pass);
            return con;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error de conexión a la base de datos:\\n" + e.toString(),
                    "Error de conexión", JOptionPane.ERROR_MESSAGE);
        }
        //System.out.println("Conexión NO establecida."); // Agregar esta línea
        return null;
    }
}
