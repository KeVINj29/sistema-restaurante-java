package Modelo;

public class Privilegio {
    private int roleId;
    private boolean orden;
    private boolean historialPedidos;
    private boolean modificacionDatosEmpresa;
    private boolean configuracionSalasMesas;
    private boolean edicionProductos;
    private boolean habilitarUsuarios;
    private boolean employeeEdition; // Nuevo atributo para la edición de empleados

    public Privilegio() {
    }

    public Privilegio(int roleId, boolean orden, boolean historialPedidos, boolean modificacionDatosEmpresa, boolean configuracionSalasMesas, boolean edicionProductos, boolean habilitarUsuarios, boolean employeeEdition) {
        this.roleId = roleId;
        this.orden = orden;
        this.historialPedidos = historialPedidos;
        this.modificacionDatosEmpresa = modificacionDatosEmpresa;
        this.configuracionSalasMesas = configuracionSalasMesas;
        this.edicionProductos = edicionProductos;
        this.habilitarUsuarios = habilitarUsuarios;
        this.employeeEdition = employeeEdition;
    }

    // Getters y Setters para todos los atributos

    public int getRoleId() {
        return roleId;
    }

    public void setRoleId(int roleId) {
        this.roleId = roleId;
    }

    public boolean isOrden() {
        return orden;
    }

    public void setOrden(boolean orden) {
        this.orden = orden;
    }

    public boolean isHistorialPedidos() {
        return historialPedidos;
    }

    public void setHistorialPedidos(boolean historialPedidos) {
        this.historialPedidos = historialPedidos;
    }

    public boolean isModificacionDatosEmpresa() {
        return modificacionDatosEmpresa;
    }

    public void setModificacionDatosEmpresa(boolean modificacionDatosEmpresa) {
        this.modificacionDatosEmpresa = modificacionDatosEmpresa;
    }

    public boolean isConfiguracionSalasMesas() {
        return configuracionSalasMesas;
    }

    public void setConfiguracionSalasMesas(boolean configuracionSalasMesas) {
        this.configuracionSalasMesas = configuracionSalasMesas;
    }

    public boolean isEdicionProductos() {
        return edicionProductos;
    }

    public void setEdicionProductos(boolean edicionProductos) {
        this.edicionProductos = edicionProductos;
    }

    public boolean isHabilitarUsuarios() {
        return habilitarUsuarios;
    }

    public void setHabilitarUsuarios(boolean habilitarUsuarios) {
        this.habilitarUsuarios = habilitarUsuarios;
    }

    // Getter y Setter para employeeEdition
    public boolean isEmployeeEdition() {
        return employeeEdition;
    }

    public void setEmployeeEdition(boolean employeeEdition) {
        this.employeeEdition = employeeEdition;
    }
}