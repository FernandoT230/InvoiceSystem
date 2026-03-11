package modelo;

import java.sql.Timestamp;

public class FacturaResumen {
    private final String codFactura;
    private final String clienteCedula;
    private final String clienteNombre;
    private final String empleadoCodigo;
    private final String detallesTexto;
    private final double total;
    private final Timestamp fecha;

    public FacturaResumen(String codFactura, String clienteCedula, String clienteNombre,
                          String empleadoCodigo, String detallesTexto, double total, Timestamp fecha) {
        this.codFactura = codFactura;
        this.clienteCedula = clienteCedula;
        this.clienteNombre = clienteNombre;
        this.empleadoCodigo = empleadoCodigo;
        this.detallesTexto = detallesTexto;
        this.total = total;
        this.fecha = fecha;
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
}
