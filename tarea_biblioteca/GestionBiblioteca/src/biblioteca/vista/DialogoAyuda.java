package biblioteca.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;

/** Manual de uso de la aplicación, organizado por temas en pestañas. */
public class DialogoAyuda extends JDialog {

    private static final long serialVersionUID = 1L;

    public static final int TEMA_LIBROS = 0;
    public static final int TEMA_AUTORES = 1;
    public static final int TEMA_BUSQUEDA = 2;
    public static final int TEMA_ARCHIVOS = 3;
    public static final int TEMA_ATAJOS = 4;

    private final JTabbedPane pestanas = new JTabbedPane();

    public DialogoAyuda(JFrame padre) {
        super(padre, "Manual de uso", true);
        pestanas.addTab("Libros", pagina(
                "<h2>Administrar libros</h2>"
                + "<ol><li>Vaya a la pestaña <b>Libros</b>.</li>"
                + "<li>Presione <b>Nuevo</b> para limpiar el formulario.</li>"
                + "<li>Escriba el título, elija el autor, el año y las páginas.</li>"
                + "<li>Seleccione el <b>género</b> con los botones de opción.</li>"
                + "<li>Escriba una descripción en el área de texto.</li>"
                + "<li>Presione <b>Guardar</b>.</li></ol>"
                + "<p>Para <b>editar</b>, haga clic sobre un libro de la tabla, cambie los datos y presione "
                + "<b>Guardar</b>. Para <b>eliminar</b>, selecciónelo y presione <b>Eliminar</b>.</p>"
                + "<p>Los campos marcados con * son obligatorios.</p>"));
        pestanas.addTab("Autores", pagina(
                "<h2>Administrar autores</h2>"
                + "<p>En la pestaña <b>Autores</b> se registran los escritores. Un libro siempre debe "
                + "tener un autor, por lo que conviene crear primero los autores.</p>"
                + "<p>Al seleccionar un autor se muestran sus datos y la lista de sus libros. "
                + "Si se elimina un autor, también se eliminan sus libros (se pide confirmación).</p>"));
        pestanas.addTab("Búsqueda", pagina(
                "<h2>Buscar y filtrar</h2>"
                + "<p>Sobre la tabla de libros hay tres criterios que se pueden combinar:</p>"
                + "<ul><li><b>Título</b>: parte del título.</li>"
                + "<li><b>Autor</b>: parte del nombre o apellido del autor.</li>"
                + "<li><b>Género</b>: un género específico o todos.</li></ul>"
                + "<p>El resultado se actualiza mientras escribe. Use <b>Quitar filtros</b> para ver todo. "
                + "También puede ordenar la tabla haciendo clic en el encabezado de cada columna.</p>"));
        pestanas.addTab("Guardar y cargar", pagina(
                "<h2>Archivos</h2>"
                + "<ul><li><b>Archivo &gt; Guardar</b> (Ctrl+S): guarda libros y autores en un archivo .dat.</li>"
                + "<li><b>Archivo &gt; Abrir</b> (Ctrl+O): carga un archivo guardado anteriormente.</li>"
                + "<li><b>Archivo &gt; Exportar</b>: genera archivos CSV que se abren con Excel.</li>"
                + "<li><b>Archivo &gt; Nuevo</b>: empieza una biblioteca vacía.</li></ul>"
                + "<p>Al cerrar, si hay cambios sin guardar, la aplicación pregunta si desea guardarlos.</p>"));
        pestanas.addTab("Atajos", pagina(
                "<h2>Atajos de teclado</h2><table border='1' cellpadding='4'>"
                + "<tr><td>Ctrl+N</td><td>Nueva biblioteca</td></tr>"
                + "<tr><td>Ctrl+O</td><td>Abrir archivo</td></tr>"
                + "<tr><td>Ctrl+S</td><td>Guardar</td></tr>"
                + "<tr><td>Ctrl+L</td><td>Nuevo libro</td></tr>"
                + "<tr><td>Ctrl+U</td><td>Nuevo autor</td></tr>"
                + "<tr><td>Ctrl+F</td><td>Buscar libros</td></tr>"
                + "<tr><td>F1</td><td>Manual de uso</td></tr>"
                + "<tr><td>Ctrl+Q</td><td>Salir</td></tr></table>"));

        JButton cerrar = new JButton("Cerrar");
        cerrar.addActionListener(e -> dispose());
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        sur.add(cerrar);

        getContentPane().add(pestanas, BorderLayout.CENTER);
        getContentPane().add(sur, BorderLayout.SOUTH);
        setSize(560, 420);
        setLocationRelativeTo(padre);
    }

    /** Selecciona el tema (pestaña) que se mostrará al abrir. */
    public DialogoAyuda mostrarTema(int tema) {
        pestanas.setSelectedIndex(tema);
        return this;
    }

    private JScrollPane pagina(String html) {
        JEditorPane panel = new JEditorPane("text/html",
                "<html><body style='font-family:sans-serif; padding:8px'>" + html + "</body></html>");
        panel.setEditable(false);
        panel.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        return new JScrollPane(panel);
    }
}
