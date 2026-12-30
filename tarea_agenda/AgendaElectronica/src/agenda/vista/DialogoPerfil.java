package agenda.vista;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.io.File;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Ventana "Perfil del estudiante" (menú Información).
 * Si en la carpeta del programa existe un archivo "foto.jpg" o "foto.png",
 * se muestra como foto de perfil; si no, se dibujan las iniciales.
 */
public class DialogoPerfil extends JDialog {

    private static final long serialVersionUID = 1L;

    // ---- Datos del estudiante ----
    public static final String NOMBRE = "Rolando Stalin Campusano Compres";
    public static final String ASIGNATURA = "Programación 1";
    public static final String TAREA = "Tema 6 - Base de datos";
    public static final String PROYECTO = "Agenda electrónica de eventos";
    public static final String TECNOLOGIAS = "Java Swing + SQLite (JDBC)";

    public DialogoPerfil(JFrame padre) {
        super(padre, "Perfil del estudiante", true);

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(VentanaAgenda.COLOR_PRINCIPAL);
        encabezado.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JLabel titulo = new JLabel("Perfil del estudiante");
        titulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        titulo.setForeground(Color.WHITE);
        encabezado.add(titulo, BorderLayout.CENTER);

        JPanel cuerpo = new JPanel(new BorderLayout(18, 0));
        cuerpo.setBorder(BorderFactory.createEmptyBorder(18, 18, 10, 18));
        cuerpo.add(new PanelFoto(), BorderLayout.WEST);

        JPanel datos = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(5, 4, 5, 4);
        String[][] filas = {
            {"Nombre:", NOMBRE},
            {"Asignatura:", ASIGNATURA},
            {"Tarea:", TAREA},
            {"Proyecto:", PROYECTO},
            {"Tecnologías:", TECNOLOGIAS},
        };
        for (int i = 0; i < filas.length; i++) {
            c.gridy = i;
            c.gridx = 0;
            JLabel etiqueta = new JLabel(filas[i][0]);
            etiqueta.setFont(etiqueta.getFont().deriveFont(Font.BOLD));
            etiqueta.setForeground(VentanaAgenda.COLOR_PRINCIPAL);
            datos.add(etiqueta, c);
            c.gridx = 1;
            datos.add(new JLabel(filas[i][1]), c);
        }
        cuerpo.add(datos, BorderLayout.CENTER);

        JButton cerrar = new JButton("Cerrar");
        cerrar.addActionListener(e -> dispose());
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        sur.add(cerrar);

        getContentPane().add(encabezado, BorderLayout.NORTH);
        getContentPane().add(cuerpo, BorderLayout.CENTER);
        getContentPane().add(sur, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(cerrar);
        pack();
        setResizable(false);
        setLocationRelativeTo(padre);
    }

    /** Dibuja la foto (si existe) o las iniciales dentro de un círculo. */
    private static class PanelFoto extends JPanel {

        private static final long serialVersionUID = 1L;
        private static final int TAM = 120;
        private transient Image foto;

        PanelFoto() {
            setPreferredSize(new Dimension(TAM + 8, TAM + 8));
            setOpaque(false);
            for (String nombre : new String[] {"foto.jpg", "foto.png"}) {
                File f = new File(nombre);
                if (f.exists()) {
                    try {
                        foto = ImageIO.read(f);
                        break;
                    } catch (Exception ex) {
                        foto = null;
                    }
                }
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Ellipse2D circulo = new Ellipse2D.Double(4, 4, TAM, TAM);
            if (foto != null) {
                g2.setClip(circulo);
                g2.drawImage(foto, 4, 4, TAM, TAM, null);
                g2.setClip(null);
            } else {
                g2.setColor(VentanaAgenda.COLOR_PRINCIPAL);
                g2.fill(circulo);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 44));
                String iniciales = "RC";
                FontMetrics fm = g2.getFontMetrics();
                int x = 4 + (TAM - fm.stringWidth(iniciales)) / 2;
                int y = 4 + (TAM - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(iniciales, x, y);
            }
            g2.setStroke(new BasicStroke(3f));
            g2.setColor(VentanaAgenda.COLOR_ACENTO);
            g2.draw(circulo);
            g2.dispose();
        }
    }
}
