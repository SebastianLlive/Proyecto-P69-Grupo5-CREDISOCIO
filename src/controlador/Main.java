package controlador;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

import vista.LoginView;

/**
 * Clase principal. Arranca la aplicacion CrediSocio.
 */
public class Main {

    public static void main(String[] args) {
        Controlador controladores = new Controlador();
        PrepararArchivos hilo = new PrepararArchivos(controladores);
        hilo.setName("Preparar archivos TXT");
        hilo.start();
        try {
            hilo.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
        if (hilo.getError() != null) {
            javax.swing.JOptionPane.showMessageDialog(null, "No se pudieron abrir los TXT: " + hilo.getError());
            return;
        }
        usarEstiloNimbus();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                LoginView login = new LoginView(controladores);
                login.setVisible(true);
            }
        });
    }

    private static void usarEstiloNimbus() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if (info.getName().equals("Nimbus")) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                | UnsupportedLookAndFeelException e) {
            System.err.println("No se pudo aplicar el estilo Nimbus, se usa el de por defecto.");
        }
    }
}
