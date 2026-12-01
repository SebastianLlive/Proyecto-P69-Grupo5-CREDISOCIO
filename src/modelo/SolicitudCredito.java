package modelo;

public class SolicitudCredito {
    private final String usuario;
    private final String fecha;
    private final String monto;
    private final String meses;
    private final String estado;

    public SolicitudCredito(String usuario, String fecha, String monto, String meses, String estado) {
        this.usuario = usuario;
        this.fecha = fecha;
        this.monto = monto;
        this.meses = meses;
        this.estado = estado;
    }

    @Override
    public String toString() {
        return String.join(";", usuario, fecha, monto, meses, estado);
    }
}
