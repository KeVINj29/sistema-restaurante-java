package Modelo;

public class Usuario {
    private int id;
    private int empleadoId;
    private String nombreUsuario;
    private String password;
    private String nombreEmpleado; // Nuevo atributo

    public Usuario() {
    }

    public Usuario(int id, int empleadoId, String nombreUsuario, String password, String nombreEmpleado) { // Modifica el constructor si es necesario
        this.id = id;
        this.empleadoId = empleadoId;
        this.nombreUsuario = nombreUsuario;
        this.password = password;
        this.nombreEmpleado = nombreEmpleado;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getEmpleadoId() {
        return empleadoId;
    }

    public void setEmpleadoId(int empleadoId) {
        this.empleadoId = empleadoId;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}