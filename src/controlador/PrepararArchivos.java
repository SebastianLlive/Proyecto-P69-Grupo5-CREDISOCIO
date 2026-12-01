package controlador;

import java.io.IOException;

/** Prepara los tres TXT antes de habilitar los formularios. */
public class PrepararArchivos extends Thread {
    private final Controlador controlador;
    private String error;

    public PrepararArchivos(Controlador controlador) {
        this.controlador = controlador;
    }

    @Override
    public void run() {
        try {
            controlador.prepararArchivos();
        } catch (IOException e) {
            error = e.getMessage();
            if (error == null) error = e.toString();
        }
    }

    public String getError() {
        return error;
    }
}
