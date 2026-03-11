package modelo;

public class Empleado {
    private String nombre1;
    private String cedula;
    private String usuario;
    private String rol;

    public Empleado(String nombre1, String cedula, String usuario, String rol) {
        this.nombre1 = nombre1;
        this.cedula = cedula;
        this.usuario = usuario;
        this.rol = rol;
    }

    public String getNombre1() {
        return nombre1;
    }

    public void setNombre1(String nombre1) {
        this.nombre1 = nombre1;
    }

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}
