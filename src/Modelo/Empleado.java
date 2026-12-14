package Modelo;

public class Empleado {
    private int id;
    private String nombre;
    private int salario;
    private String rol;
    private String horarioEntrada; // Nuevo atributo
    private String horarioSalida;  // Nuevo atributo

    public Empleado() {
    }

    public Empleado(int id, String nombre, int salario, String rol, String horarioEntrada, String horarioSalida) {
        this.id = id;
        this.nombre = nombre;
        this.salario = salario;
        this.rol = rol;
        this.horarioEntrada = horarioEntrada;
        this.horarioSalida = horarioSalida;
    }

    // Getters y setters para todos los atributos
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

    public int getSalario() {
        return salario;
    }

    public void setSalario(int salario) {
        this.salario = salario;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getHorarioEntrada() {
        return horarioEntrada;
    }

    public void setHorarioEntrada(String horarioEntrada) {
        this.horarioEntrada = horarioEntrada;
    }

    public String getHorarioSalida() {
        return horarioSalida;
    }

    public void setHorarioSalida(String horarioSalida) {
        this.horarioSalida = horarioSalida;
    }
}