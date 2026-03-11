package modelo;

public class DetalleFactura {
    private final String codProducto;
    private final int cantidad;
    private final double precio; // subtotal de la línea

    public DetalleFactura(String codProducto, int cantidad, double precio) {
        this.codProducto = codProducto;
        this.cantidad = cantidad;
        this.precio = precio;
    }

    public String getCodProducto() {
        return codProducto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getPrecio() {
        return precio;
    }
}
