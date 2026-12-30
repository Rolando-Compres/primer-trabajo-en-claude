package biblioteca.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;

import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

import biblioteca.modelo.Genero;
import biblioteca.servicio.BibliotecaServicio;

/**
 * Ventana principal de la aplicación. Contiene:
 * <ul>
 *   <li>la barra de menús (JMenuBar) con los menús Archivo, Editar y Ayuda;</li>
 *   <li>un encabezado con el nombre del sistema;</li>
 *   <li>pestañas (JTabbedPane) para Libros y Autores;</li>
 *   <li>una barra de estado.</li>
 * </ul>
 * Implementa {@link OyenteCambios} para enterarse de los cambios en los paneles.
 */
public class VentanaPrincipal extends JFrame implements OyenteCambios {

    private static final long serialVersionUID = 1L;
    private static final String TITULO = "Sistema de Gestión de Biblioteca";

    private final transient BibliotecaServicio servicio;
    private final JTabbedPane pestanas = new JTabbedPane();
    private final PanelLibros panelLibros;
    private final PanelAutores panelAutores;
    private final JLabel lblEstado = new JLabel("Listo.");
    private final JLabel lblTotales = new JLabel();

    public VentanaPrincipal(BibliotecaServicio servicio) {
        super(TITULO);
        this.servicio = servicio;
        this.panelLibros = new PanelLibros(servicio, this);
        this.panelAutores = new PanelAutores(servicio, this);

        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });

        setJMenuBar(crearMenu());
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(crearEncabezado(), BorderLayout.NORTH);
        pestanas.addTab("  Libros  ", panelLibros);
        pestanas.addTab("  Autores  ", panelAutores);
        pestanas.setToolTipTextAt(0, "Crear, editar, eliminar y buscar libros");
        pestanas.setToolTipTextAt(1, "Crear, editar y eliminar autores");
        pestanas.addChangeListener(e -> actualizarTotales());
        getContentPane().add(pestanas, BorderLayout.CENTER);
        getContentPane().add(crearBarraEstado(), BorderLayout.SOUTH);

        setMinimumSize(new Dimension(1100, 680));
        setSize(1200, 720);
        setLocationRelativeTo(null);
        actualizarTitulo();
        actualizarTotales();
    }

    // ------------------------------------------------------------------- partes

    private JPanel crearEncabezado() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Estilo.AZUL);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel titulo = new JLabel(TITULO);
        titulo.setFont(Estilo.TITULO);
        titulo.setForeground(Color.WHITE);
        JLabel subtitulo = new JLabel("Administre libros y autores: registre, edite, elimine, busque y filtre.");
        subtitulo.setFont(Estilo.SUBTITULO);
        subtitulo.setForeground(Estilo.AZUL_CLARO);
        panel.add(titulo, BorderLayout.NORTH);
        panel.add(subtitulo, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearBarraEstado() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        panel.add(lblEstado, BorderLayout.WEST);
        panel.add(lblTotales, BorderLayout.EAST);
        return panel;
    }

    private JMenuBar crearMenu() {
        JMenuBar barra = new JMenuBar();

        // ---- Archivo
        JMenu archivo = new JMenu("Archivo");
        archivo.setMnemonic(KeyEvent.VK_A);
        archivo.add(item("Nuevo", KeyEvent.VK_N, e -> nuevaBiblioteca()));
        archivo.add(item("Abrir...", KeyEvent.VK_O, e -> abrir()));
        archivo.addSeparator();
        archivo.add(item("Guardar", KeyEvent.VK_S, e -> guardar()));
        archivo.add(item("Guardar como...", 0, e -> guardarComo()));
        archivo.addSeparator();
        JMenu exportar = new JMenu("Exportar");                 // submenú
        exportar.add(item("Libros a CSV...", 0, e -> exportar(true)));
        exportar.add(item("Autores a CSV...", 0, e -> exportar(false)));
        archivo.add(exportar);
        archivo.add(item("Cargar datos de ejemplo", 0, e -> cargarEjemplo()));
        archivo.addSeparator();
        archivo.add(item("Salir", KeyEvent.VK_Q, e -> salir()));

        // ---- Editar
        JMenu editar = new JMenu("Editar");
        editar.setMnemonic(KeyEvent.VK_E);
        editar.add(item("Nuevo libro", KeyEvent.VK_L, e -> irALibros().nuevo()));
        editar.add(item("Nuevo autor", KeyEvent.VK_U, e -> {
            pestanas.setSelectedComponent(panelAutores);
            panelAutores.nuevo();
        }));
        editar.addSeparator();
        editar.add(item("Buscar libros", KeyEvent.VK_F, e -> irALibros().enfocarBusqueda()));
        JMenu porGenero = new JMenu("Filtrar por género");      // submenú
        porGenero.add(item("Todos los géneros", 0, e -> irALibros().quitarFiltros()));
        porGenero.addSeparator();
        for (Genero g : Genero.values()) {
            porGenero.add(item(g.getNombreVisible(), 0, e -> irALibros().aplicarFiltro("", "", g)));
        }
        editar.add(porGenero);

        // ---- Ayuda
        JMenu ayuda = new JMenu("Ayuda");
        ayuda.setMnemonic(KeyEvent.VK_Y);
        JMenuItem manual = item("Manual de uso", 0, e -> mostrarAyuda(DialogoAyuda.TEMA_LIBROS));
        manual.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        ayuda.add(manual);
        JMenu temas = new JMenu("Temas de ayuda");              // submenú
        temas.add(item("Administrar libros", 0, e -> mostrarAyuda(DialogoAyuda.TEMA_LIBROS)));
        temas.add(item("Administrar autores", 0, e -> mostrarAyuda(DialogoAyuda.TEMA_AUTORES)));
        temas.add(item("Buscar y filtrar", 0, e -> mostrarAyuda(DialogoAyuda.TEMA_BUSQUEDA)));
        temas.add(item("Guardar y cargar", 0, e -> mostrarAyuda(DialogoAyuda.TEMA_ARCHIVOS)));
        ayuda.add(temas);
        ayuda.add(item("Atajos de teclado", 0, e -> mostrarAyuda(DialogoAyuda.TEMA_ATAJOS)));
        ayuda.addSeparator();
        ayuda.add(item("Acerca de...", 0, e -> new DialogoAcercaDe(this).setVisible(true)));

        barra.add(archivo);
        barra.add(editar);
        barra.add(ayuda);
        return barra;
    }

    /** Crea un JMenuItem con atajo Ctrl+tecla (si tecla != 0) y su acción. */
    private JMenuItem item(String texto, int tecla, ActionListener accion) {
        JMenuItem item = new JMenuItem(texto);
        if (tecla != 0) {
            item.setAccelerator(KeyStroke.getKeyStroke(tecla, InputEvent.CTRL_DOWN_MASK));
        }
        item.addActionListener(accion);
        return item;
    }

    private PanelLibros irALibros() {
        pestanas.setSelectedComponent(panelLibros);
        return panelLibros;
    }

    private void mostrarAyuda(int tema) {
        new DialogoAyuda(this).mostrarTema(tema).setVisible(true);
    }

    // ------------------------------------------------------------ OyenteCambios

    @Override
    public void datosCambiados() {
        panelLibros.refrescar();
        panelAutores.refrescar();
        actualizarTitulo();
        actualizarTotales();
    }

    @Override
    public void mostrarEstado(String mensaje) {
        lblEstado.setText(mensaje);
    }

    private void actualizarTitulo() {
        File f = servicio.getArchivoActual();
        String nombre = f == null ? "Sin título" : f.getName();
        setTitle(TITULO + " - " + nombre + (servicio.isModificado() ? " *" : ""));
    }

    private void actualizarTotales() {
        lblTotales.setText("Libros: " + servicio.listarLibros().size()
                + "   |   Autores: " + servicio.listarAutores().size());
    }

    // ----------------------------------------------------------------- archivos

    private void nuevaBiblioteca() {
        if (!confirmarCambiosPendientes()) {
            return;
        }
        servicio.nuevo();
        recargarTodo("Nueva biblioteca vacía.");
    }

    private void cargarEjemplo() {
        if (!confirmarCambiosPendientes()) {
            return;
        }
        servicio.cargarDatosDeEjemplo();
        recargarTodo("Se cargaron los datos de ejemplo.");
    }

    private void abrir() {
        if (!confirmarCambiosPendientes()) {
            return;
        }
        JFileChooser selector = crearSelector("Abrir biblioteca", "Archivos de biblioteca (*.dat)", "dat");
        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                servicio.cargar(selector.getSelectedFile());
                recargarTodo("Archivo cargado: " + selector.getSelectedFile().getName());
            } catch (IOException ex) {
                error("No se pudo abrir el archivo:\n" + ex.getMessage());
            }
        }
    }

    /** Guarda en el archivo actual, o pide uno si todavía no tiene. */
    public boolean guardar() {
        if (servicio.getArchivoActual() == null) {
            return guardarComo();
        }
        return guardarEn(servicio.getArchivoActual());
    }

    private boolean guardarComo() {
        JFileChooser selector = crearSelector("Guardar biblioteca", "Archivos de biblioteca (*.dat)", "dat");
        selector.setSelectedFile(new File("biblioteca.dat"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return false;
        }
        return guardarEn(conExtension(selector.getSelectedFile(), "dat"));
    }

    private boolean guardarEn(File archivo) {
        try {
            servicio.guardar(archivo);
            actualizarTitulo();
            mostrarEstado("Datos guardados en " + archivo.getAbsolutePath());
            JOptionPane.showMessageDialog(this, "La biblioteca se guardó correctamente en:\n"
                    + archivo.getAbsolutePath(), "Guardado", JOptionPane.INFORMATION_MESSAGE);
            return true;
        } catch (IOException ex) {
            error("No se pudo guardar el archivo:\n" + ex.getMessage());
            return false;
        }
    }

    private void exportar(boolean libros) {
        String nombre = libros ? "libros.csv" : "autores.csv";
        JFileChooser selector = crearSelector("Exportar a CSV", "Archivos CSV (*.csv)", "csv");
        selector.setSelectedFile(new File(nombre));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File archivo = conExtension(selector.getSelectedFile(), "csv");
        try {
            if (libros) {
                servicio.exportarLibros(archivo);
            } else {
                servicio.exportarAutores(archivo);
            }
            mostrarEstado("Exportado a " + archivo.getAbsolutePath());
            JOptionPane.showMessageDialog(this, "Exportación completada:\n" + archivo.getAbsolutePath(),
                    "Exportar", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            error("No se pudo exportar:\n" + ex.getMessage());
        }
    }

    private void recargarTodo(String mensaje) {
        panelLibros.quitarFiltros();
        panelLibros.nuevo();
        panelAutores.nuevo();
        datosCambiados();
        mostrarEstado(mensaje);
    }

    /** Si hay cambios sin guardar pregunta qué hacer. Devuelve false si el usuario cancela. */
    private boolean confirmarCambiosPendientes() {
        if (!servicio.isModificado()) {
            return true;
        }
        int r = JOptionPane.showConfirmDialog(this,
                "Hay cambios sin guardar. ¿Desea guardarlos?", "Cambios pendientes",
                JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            return guardar();
        }
        return r == JOptionPane.NO_OPTION;
    }

    private void salir() {
        if (confirmarCambiosPendientes()) {
            dispose();
            System.exit(0);
        }
    }

    private JFileChooser crearSelector(String titulo, String descripcion, String extension) {
        JFileChooser selector = new JFileChooser(new File(System.getProperty("user.dir")));
        selector.setDialogTitle(titulo);
        selector.setFileFilter(new FileNameExtensionFilter(descripcion, extension));
        return selector;
    }

    private File conExtension(File archivo, String extension) {
        if (archivo.getName().toLowerCase().endsWith("." + extension)) {
            return archivo;
        }
        return new File(archivo.getParentFile(), archivo.getName() + "." + extension);
    }

    private void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ---------------------------------------------- acceso para pruebas/capturas

    public PanelLibros getPanelLibros() {
        return panelLibros;
    }

    public PanelAutores getPanelAutores() {
        return panelAutores;
    }

    public JTabbedPane getPestanas() {
        return pestanas;
    }
}
