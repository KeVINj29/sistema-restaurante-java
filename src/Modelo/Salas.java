package Modelo;

public class Salas {
    private int id;
    private String name; // Corresponde a la columna 'name' en la tabla 'salas'
    private Integer n_tables; // Corresponde a la columna 'n_tables' en la tabla 'salas'

    // Constructor con argumentos
    public Salas(int id, String name, Integer n_tables) {
        this.id = id;
        this.name = name;
        this.n_tables = n_tables;
    }

    // Constructor sin argumentos (necesario para la creación de objetos vacíos en SalasDao)
    public Salas() {
        this.id = 0;
        this.name = "";
        this.n_tables = null;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Integer getN_tables() {
        return n_tables;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setN_tables(Integer n_tables) {
        this.n_tables = n_tables;
    }
}