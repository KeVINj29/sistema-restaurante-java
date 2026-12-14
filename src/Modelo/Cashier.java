package Modelo;

public class Cashier {
    private int id;
    private int employeeId; // Clave foránea a la tabla empleado
    private int cashId;     // Clave foránea a la tabla de cajas
    private Empleado empleado; // Agrega este atributo

    // Constructor
    public Cashier() {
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

    public int getCashId() {
        return cashId;
    }

    public void setCashId(int cashId) {
        this.cashId = cashId;
    }

    public Empleado getEmpleado() {
        return empleado;
    }

    public void setEmpleado(Empleado empleado) {
        this.empleado = empleado;
    }

    // ... otros atributos, getters y setters ...
}