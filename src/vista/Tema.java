package vista;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * Colores, fuentes y metodos para crear componentes con el mismo estilo en
 * todas las ventanas.
 */
public class Tema {

    public static final Color AZUL_OSCURO = new Color(20, 40, 80);
    public static final Color AZUL = new Color(37, 99, 235);
    public static final Color AZUL_CLARO = new Color(219, 234, 254);
    public static final Color VERDE = new Color(22, 163, 74);
    public static final Color ROJO = new Color(220, 38, 38);
    public static final Color NARANJA = new Color(234, 138, 20);
    public static final Color FONDO = new Color(243, 246, 251);
    public static final Color BLANCO = Color.WHITE;
    public static final Color GRIS_TEXTO = new Color(100, 110, 130);
    public static final Color BORDE = new Color(215, 222, 235);

    public static final Font FUENTE = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FUENTE_NEGRITA = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font TITULO = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font SUBTITULO = new Font("Segoe UI", Font.PLAIN, 14);

    private Tema() {
    }

    /** Boton con fondo de color y esquinas redondeadas. */
    public static JButton crearBoton(String texto, Color color) {
        JButton boton = new JButton(texto);
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFont(FUENTE_NEGRITA);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setContentAreaFilled(true);
        boton.setOpaque(true);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(140, 38));
        return boton;
    }

    public static JLabel crearTitulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(TITULO);
        label.setForeground(AZUL_OSCURO);
        return label;
    }

    public static JLabel crearSubtitulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(SUBTITULO);
        label.setForeground(GRIS_TEXTO);
        return label;
    }

    public static JLabel crearEtiqueta(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(FUENTE_NEGRITA);
        label.setForeground(AZUL_OSCURO);
        return label;
    }
    public static void estilizarCampo(JTextField campo) {
        campo.setFont(FUENTE);
        campo.setPreferredSize(new Dimension(220, 36));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE, 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
    }
    public static void agregarCampo(JPanel panel, int fila, String etiqueta, JComponent campo) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = fila * 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(fila == 0 ? 0 : 12, 0, 4, 0);
        panel.add(crearEtiqueta(etiqueta), gbc);

        gbc.gridy = fila * 2 + 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        panel.add(campo, gbc);
    }

    /** Agrega un componente que ocupa todo el ancho (botones, textos). */
    public static void agregarFila(JPanel panel, int fila, JComponent componente) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = fila * 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.insets = new Insets(14, 0, 0, 0);
        panel.add(componente, gbc);
    }

    /** Empuja los componentes hacia arriba para que no se estiren. */
    public static void agregarRelleno(JPanel panel, int fila) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = fila * 2;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.VERTICAL;
        panel.add(new JLabel(), gbc);
    }
}
