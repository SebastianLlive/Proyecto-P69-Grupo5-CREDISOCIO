package modelo;

public class Aporte {
    private final String usuario;
    private final String fecha;
    private final String monto;

    public Aporte(String usuario, String fecha, String monto) {
        this.usuario = usuario;
        this.fecha = fecha;
        this.monto = monto;
    }

    @Override
    public String toString() {
        return String.join(";", usuario, fecha, monto);
    }
}