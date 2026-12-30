package biblioteca.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Ventana "Acerca de" con información de la aplicación. */
public class DialogoAcercaDe extends JDialog {

    private static final long serialVersionUID = 1L;

    public DialogoAcercaDe(JFrame padre) {
        super(padre, "Acerca de", true);

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(Estilo.AZUL);
        encabezado.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel titulo = new JLabel("Sistema de Gestión de Biblioteca");
        titulo.setFont(Estilo.TITULO);
        titulo.setForeground(Color.WHITE);
        encabezado.add(titulo, BorderLayout.CENTER);

        JLabel cuerpo = new JLabel("<html><div style='width:330px'>"
                + "<p><b>Versión:</b> 1.0</p><br>"
                + "<p>Aplicación de escritorio desarrollada en <b>Java Swing</b> para la "
                + "asignatura de Programación Orientada a Objetos.</p><br>"
                + "<p><b>Conceptos aplicados:</b> herencia, clases abstractas, interfaces, "
                + "polimorfismo, genéricos, encapsulamiento, paquetes, excepciones propias "
                + "y serialización de objetos.</p></div></html>", SwingConstants.LEFT);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));

        JButton aceptar = new JButton("Aceptar");
        aceptar.addActionListener(e -> dispose());
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        sur.add(aceptar);

        getContentPane().add(encabezado, BorderLayout.NORTH);
        getContentPane().add(cuerpo, BorderLayout.CENTER);
        getContentPane().add(sur, BorderLayout.SOUTH);
        pack();
        setResizable(false);
        setLocationRelativeTo(padre);
    }
}
