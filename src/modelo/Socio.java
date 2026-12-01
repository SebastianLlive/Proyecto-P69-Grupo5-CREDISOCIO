package modelo;

public class Socio {
    private final String usuario;
    private final String nombre;
    private final String claveProtegida;

    public Socio(String usuario, String nombre, String claveProtegida) {
        this.usuario = usuario;
        this.nombre = nombre;
        this.claveProtegida = claveProtegida;
    }

    @Override
    public String toString() {
        return String.join(";", usuario, nombre, claveProtegida);
    }
}
