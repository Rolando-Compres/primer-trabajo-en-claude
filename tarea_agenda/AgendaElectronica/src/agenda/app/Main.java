package agenda.app;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Locale;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import agenda.datos.ConexionBD;
import agenda.datos.EventoDAO;
import agenda.datos.EventoDAOSQLite;
import agenda.modelo.Categoria;
import agenda.modelo.Evento;
import agenda.vista.VentanaAgenda;

/**
 * Punto de entrada de la Agenda Electrónica.
 * Crea la base de datos (si no existe) y abre la ventana principal.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        configurarInterfaz();
        SwingUtilities.invokeLater(() -> {
            try {
                ConexionBD conexion = new ConexionBD();
                conexion.crearTablas();
                EventoDAO dao = new EventoDAOSQLite(conexion);
                if (dao.contar() == 0) {
                    cargarEventosDeEjemplo(dao);
                }
                new VentanaAgenda(dao).setVisible(true);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                        "No se pudo abrir la base de datos.\n" + e.getMessage()
                        + "\n\nVerifique que el archivo lib/sqlite-jdbc-3.41.2.2.jar esté en el classpath.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    /** Diálogos en español y aspecto "Nimbus" (incluido en Java). */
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
            // Si falla se usa el aspecto por defecto.
        }
    }

    /** La primera vez que se usa la agenda se agregan algunos eventos de ejemplo. */
    public static void cargarEventosDeEjemplo(EventoDAO dao) throws SQLException {
        LocalDate hoy = LocalDate.now();
        Evento[] ejemplos = {
            new Evento("Entrega tarea de Programación 1", hoy, LocalTime.of(23, 0), "Plataforma virtual",
                    Categoria.ESTUDIO, "Subir la agenda electrónica con base de datos y el documento con las capturas."),
            new Evento("Examen parcial de Matemática", hoy.plusDays(3), LocalTime.of(8, 0), "Aula 204",
                    Categoria.ESTUDIO, "Temas: funciones, límites y derivadas. Llevar calculadora."),
            new Evento("Cita con el dentista", hoy.plusDays(5), LocalTime.of(15, 30), "Clínica Dental Sonrisa",
                    Categoria.SALUD, "Limpieza y revisión general."),
            new Evento("Reunión de grupo del proyecto", hoy.plusDays(2), LocalTime.of(18, 0), "Biblioteca de la universidad",
                    Categoria.ESTUDIO, "Repartir las partes del proyecto final."),
            new Evento("Cumpleaños de mamá", hoy.plusDays(10), LocalTime.of(19, 0), "Casa",
                    Categoria.FAMILIA, "Comprar el pastel y el regalo."),
            new Evento("Entrevista de pasantía", hoy.plusDays(7), LocalTime.of(10, 0), "Oficina central, piso 3",
                    Categoria.TRABAJO, "Llevar currículum impreso y copia de la cédula."),
            new Evento("Partido de baloncesto", hoy.minusDays(2), LocalTime.of(17, 0), "Polideportivo",
                    Categoria.PERSONAL, "Partido amistoso con los compañeros."),
            new Evento("Pagar la factura de internet", hoy.minusDays(1), LocalTime.of(12, 0), "Banco / app móvil",
                    Categoria.OTRO, "Fecha límite de pago."),
        };
        for (Evento e : ejemplos) {
            dao.guardar(e);
        }
    }
}
