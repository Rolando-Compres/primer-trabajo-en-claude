package biblioteca.app;

import java.io.File;
import java.io.IOException;
import java.util.Locale;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import biblioteca.servicio.BibliotecaServicio;
import biblioteca.vista.VentanaPrincipal;

/**
 * Punto de entrada de la aplicación.
 * Si existe el archivo "biblioteca.dat" en la carpeta de trabajo lo carga;
 * si no, carga datos de ejemplo para que la aplicación no inicie vacía.
 */
public final class Main {

    private static final String ARCHIVO_POR_DEFECTO = "biblioteca.dat";

    private Main() {
    }

    public static void main(String[] args) {
        configurarInterfaz();
        SwingUtilities.invokeLater(() -> {
            BibliotecaServicio servicio = new BibliotecaServicio();
            File archivo = new File(ARCHIVO_POR_DEFECTO);
            if (archivo.exists()) {
                try {
                    servicio.cargar(archivo);
                } catch (IOException e) {
                    JOptionPane.showMessageDialog(null,
                            "No se pudo leer " + ARCHIVO_POR_DEFECTO + ". Se cargarán datos de ejemplo.\n"
                            + e.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
                    servicio.cargarDatosDeEjemplo();
                }
            } else {
                servicio.cargarDatosDeEjemplo();
            }
            new VentanaPrincipal(servicio).setVisible(true);
        });
    }

    /**
     * Pone los diálogos estándar en español y usa el aspecto "Nimbus"
     * (incluido en Java) para una interfaz más moderna.
     */
    public static void configurarInterfaz() {
        Locale.setDefault(new Locale("es", "ES"));
        javax.swing.JComponent.setDefaultLocale(Locale.getDefault());
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (Exception e) {
            // Si falla se usa el aspecto por defecto de Java.
        }
    }
}
