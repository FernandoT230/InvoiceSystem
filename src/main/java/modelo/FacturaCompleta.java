package modelo;

import java.sql.Timestamp;
import java.util.List;

public class FacturaCompleta {
    private final String codFactura;
    private final String clienteCedula;
    private final String clienteNombre;
    private final String clienteTelefono;
    private final String clienteDireccion;
    private final String empleadoCodigo;
    private final String detallesTexto;
    private final double total;
    private final Timestamp fecha;
    private final List<DetalleFactura> detalles;

    public FacturaCompleta(String codFactura, String clienteCedula, String clienteNombre,
                           String clienteTelefono, String clienteDireccion,
                           String empleadoCodigo, String detallesTexto,
                           double total, Timestamp fecha, List<DetalleFactura> detalles) {
        this.codFactura = codFactura;
        this.clienteCedula = clienteCedula;
        this.clienteNombre = clienteNombre;
        this.clienteTelefono = clienteTelefono;
        this.clienteDireccion = clienteDireccion;
        this.empleadoCodigo = empleadoCodigo;
        this.detallesTexto = detallesTexto;
        this.total = total;
        this.fecha = fecha;
        this.detalles = detalles;
    }

    public String getCodFactura() {
        return codFactura;
    }

    public String getClienteCedula() {
        return clienteCedula;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public String getClienteTelefono() {
        return clienteTelefono;
    }

    public String getClienteDireccion() {
        return clienteDireccion;
    }

    public String getEmpleadoCodigo() {
        return empleadoCodigo;
    }

    public String getDetallesTexto() {
        return detallesTexto;
    }

    public double getTotal() {
        return total;
    }

    public Timestamp getFecha() {
        return fecha;
    }

    public List<DetalleFactura> getDetalles() {
        return detalles;
    }
}
