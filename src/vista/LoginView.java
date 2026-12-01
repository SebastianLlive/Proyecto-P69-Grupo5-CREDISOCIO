package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import controlador.Controlador;

/**
 * Ventana de inicio de sesion.
 */
public class LoginView extends JFrame {

    private static final long serialVersionUID = 1L;

    private final Controlador controladores;

    private JTextField txtUsuario;
    private JPasswordField txtClave;
    private JCheckBox chkMostrar;
    private JLabel lblError;

    public LoginView(Controlador controladores) {
        this.controladores = controladores;
        configurarVentana();
        crearPanelIzquierdo();
        crearPanelDerecho();
    }

    private void configurarVentana() {
        setTitle("CrediSocio - Inicio de sesión");
        setSize(900, 560);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(1, 2));
    }

    /** Lado azul con el nombre del sistema. */
    private void crearPanelIzquierdo() {
        JPanel panel = new JPanel();
        panel.setBackground(Tema.AZUL_OSCURO);
        panel.setLayout(new GridBagLayout());

        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("$");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 54));
        logo.setForeground(new Color(30, 64, 175));
        logo.setOpaque(true);
        logo.setBackground(Color.WHITE);
        logo.setHorizontalAlignment(JLabel.CENTER);
        logo.setPreferredSize(new Dimension(90, 90));
        logo.setMaximumSize(new Dimension(90, 90));
        logo.setAlignmentX(0f);

        JLabel nombre = new JLabel("CrediSocio");
        nombre.setFont(new Font("Segoe UI", Font.BOLD, 40));
        nombre.setForeground(Color.WHITE);
        nombre.setAlignmentX(0f);

        JLabel frase = new JLabel("Caja de ahorro comunitaria");
        frase.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        frase.setForeground(new Color(190, 210, 255));
        frase.setAlignmentX(0f);

        contenido.add(logo);
        contenido.add(Box.createVerticalStrut(24));
        contenido.add(nombre);
        contenido.add(Box.createVerticalStrut(4));
        contenido.add(frase);
        contenido.add(Box.createVerticalStrut(36));
        contenido.add(crearPunto("Aportes y créditos en un solo lugar"));
        contenido.add(Box.createVerticalStrut(10));
        contenido.add(crearPunto("Registro de aportes mensuales"));
        contenido.add(Box.createVerticalStrut(10));
        contenido.add(crearPunto("Estado de cuenta claro para cada socio"));

        panel.add(contenido);
        add(panel);
    }

    private JLabel crearPunto(String texto) {
        JLabel label = new JLabel("✓  " + texto);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        label.setForeground(Color.WHITE);
        label.setAlignmentX(0f);
        return label;
    }

    /** Lado blanco con el formulario. */
    private void crearPanelDerecho() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setOpaque(false);
        formulario.setPreferredSize(new Dimension(320, 380));

        JLabel titulo = Tema.crearTitulo("Bienvenido");
        JLabel subtitulo = Tema.crearSubtitulo("Ingresa con tu usuario y contraseña");

        txtUsuario = new JTextField();
        Tema.estilizarCampo(txtUsuario);
        txtClave = new JPasswordField();
        txtClave.setFont(Tema.FUENTE);
        txtClave.setPreferredSize(new Dimension(220, 36));
        txtClave.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDE, 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));

        chkMostrar = new JCheckBox("Mostrar contraseña");
        chkMostrar.setOpaque(false);
        chkMostrar.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        chkMostrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (chkMostrar.isSelected()) {
                    txtClave.setEchoChar((char) 0);
                } else {
                    txtClave.setEchoChar('•');
                }
            }
        });

        lblError = new JLabel(" ");
        lblError.setForeground(Tema.ROJO);
        lblError.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        javax.swing.JButton btnIngresar = Tema.crearBoton("Ingresar", Tema.AZUL);
        btnIngresar.setPreferredSize(new Dimension(320, 42));
        btnIngresar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                iniciarSesion();
            }
        });
        // Al presionar Enter tambien se inicia sesion
        getRootPane().setDefaultButton(btnIngresar);

        JLabel ayuda = new JLabel("<html><div style='text-align:center'>Usuarios de prueba:<br>"
                + "admin / admin123 &nbsp;|&nbsp; tesorero / tesoro123<br>Socios: usuario y clave de registro</div></html>");
        ayuda.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        ayuda.setForeground(Tema.GRIS_TEXTO);
        ayuda.setHorizontalAlignment(JLabel.CENTER);

        Tema.agregarFila(formulario, 0, titulo);
        Tema.agregarFila(formulario, 1, subtitulo);
        Tema.agregarCampo(formulario, 2, "Usuario", txtUsuario);
        Tema.agregarCampo(formulario, 3, "Contraseña", txtClave);
        Tema.agregarFila(formulario, 4, chkMostrar);
        Tema.agregarFila(formulario, 5, lblError);
        Tema.agregarFila(formulario, 6, btnIngresar);
        Tema.agregarFila(formulario, 7, ayuda);

        panel.add(formulario);
        add(panel);
    }

    private void iniciarSesion() {
        try {
            controladores.iniciarSesion(
                    txtUsuario.getText(), new String(txtClave.getPassword()));
            lblError.setText(" ");
            MenuPrincipalView menu = new MenuPrincipalView(controladores);
            JFrame ventana = new JFrame("CrediSocio · "+controladores.getRol());
            ventana.setContentPane(menu);
            ventana.setSize(1200,760);
            ventana.setMinimumSize(new Dimension(900,620));
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.setLocationRelativeTo(null);
            ventana.setVisible(true);
            dispose();
        } catch (IllegalArgumentException | java.io.IOException e) {
            lblError.setText(e.getMessage());
            txtClave.setText("");
            txtClave.requestFocus();
        }
    }
}