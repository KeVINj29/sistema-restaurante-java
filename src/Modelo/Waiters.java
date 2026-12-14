package Modelo;

public class Waiters {
    private int id;
    private int employeeId; // Este es la clave foránea a la tabla empleado
    private Empleado empleado; // Agrega este atributo

    // Constructor
    public Waiters() {
        this.empleado = new Empleado(); // Inicializa para evitar NullPointerException
    }

    // Getters y setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public Empleado getEmpleado() {
        return empleado;
    }

    public void setEmpleado(Empleado empleado) {
        this.empleado = empleado;
    }

    @Override
    public String toString() {
        return empleado != null ? empleado.getNombre() : "Sin nombre";
    }
}
