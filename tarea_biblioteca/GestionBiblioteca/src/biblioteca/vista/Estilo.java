package biblioteca.vista;

import java.awt.Color;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;

/** Colores, fuentes y bordes compartidos por toda la interfaz. */
public final class Estilo {

    public static final Color AZUL = new Color(31, 78, 121);
    public static final Color AZUL_CLARO = new Color(214, 228, 240);
    public static final Color VERDE = new Color(46, 125, 50);
    public static final Color ROJO = new Color(183, 28, 28);
    public static final Color FONDO = new Color(245, 247, 250);

    public static final Font TITULO = new Font(Font.SANS_SERIF, Font.BOLD, 20);
    public static final Font SUBTITULO = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    public static final Font NEGRITA = new Font(Font.SANS_SERIF, Font.BOLD, 12);

    private Estilo() {
    }

    public static Border borde(String titulo) {
        TitledBorder b = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(AZUL, 1), titulo);
        b.setTitleColor(AZUL);
        b.setTitleFont(NEGRITA);
        return BorderFactory.createCompoundBorder(b, BorderFactory.createEmptyBorder(4, 6, 6, 6));
    }

    public static JButton boton(String texto, Color color, String ayuda) {
        JButton b = new JButton(texto);
        b.setForeground(color);
        b.setFont(NEGRITA);
        b.setToolTipText(ayuda);
        b.setFocusPainted(false);
        return b;
    }
}
