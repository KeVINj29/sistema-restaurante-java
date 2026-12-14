package Modelo;

public class Cook {
    private int id;
    private int employeeId;
    private String speciality; // Ejemplo de columna adicional

    public Cook() {
    }

    public Cook(int id, int employeeId, String speciality) {
        this.id = id;
        this.employeeId = employeeId;
        this.speciality = speciality;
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

    public String getSpeciality() {
        return speciality;
    }

    public void setSpeciality(String speciality) {
        this.speciality = speciality;
    }
}