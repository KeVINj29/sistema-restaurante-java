package Modelo;

public class Empresa {
    private int id;
    private String nombre;
    private String direccion;
    private String horarioEntrada;
    private String horarioSalida;
    private String telefono; // Nuevo atributo para el teléfono

    public Empresa() {
    }

    public Empresa(int id, String nombre, String direccion, String horarioEntrada, String horarioSalida, String telefono) {
        this.id = id;
        this.nombre = nombre;
        this.direccion = direccion;
        this.horarioEntrada = horarioEntrada;
        this.horarioSalida = horarioSalida;
        this.telefono = telefono; // Inicializa el teléfono en el constructor
    }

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

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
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

    // Nuevos métodos getter y setter para el teléfono
    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
}