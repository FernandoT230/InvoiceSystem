package modelo;

public class Producto {
    private final String codProducto;
    private final String nomProducto;
    private final double precioProducto;

    public Producto(String codProducto, String nomProducto, double precioProducto) {
        this.codProducto = codProducto;
        this.nomProducto = nomProducto;
        this.precioProducto = precioProducto;
    }

    public String getCodProducto() {
        return codProducto;
    }

    public String getNomProducto() {
        return nomProducto;
    }

    public double getPrecioProducto() {
        return precioProducto;
    }
}

