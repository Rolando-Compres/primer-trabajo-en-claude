package biblioteca.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.Year;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import biblioteca.modelo.Autor;
import biblioteca.modelo.Genero;
import biblioteca.modelo.Libro;
import biblioteca.servicio.BibliotecaServicio;
import biblioteca.servicio.FiltroLibro;
import biblioteca.servicio.ValidacionException;

/**
 * Pestaña de administración de libros. Hereda de {@link PanelBase}.
 * Incluye radio buttons para el género, un text area para la descripción
 * y un panel para buscar/filtrar por título, autor y género.
 */
public class PanelLibros extends PanelBase<Libro> {

    private static final long serialVersionUID = 1L;
    private static final String TODOS = "Todos los géneros";

    // Formulario
    private final JLabel lblId = new JLabel();
    private final JTextField txtTitulo = new JTextField();
    private final JComboBox<Autor> cmbAutor = new JComboBox<>();
    private final JTextField txtIsbn = new JTextField();
    private final JSpinner spnAnio = new JSpinner(new SpinnerNumberModel(2000, 0, Year.now().getValue(), 1));
    private final JSpinner spnPaginas = new JSpinner(new SpinnerNumberModel(100, 1, 20000, 1));
    private final ButtonGroup grupoGeneros = new ButtonGroup();
    private final Map<Genero, JRadioButton> radiosGenero = new EnumMap<>(Genero.class);
    private final JTextArea txtDescripcion = new JTextArea(6, 20);

    // Búsqueda
    private final JTextField txtBuscarTitulo = new JTextField(12);
    private final JTextField txtBuscarAutor = new JTextField(12);
    private final JComboBox<Object> cmbBuscarGenero = new JComboBox<>();

    public PanelLibros(BibliotecaServicio servicio, OyenteCambios oyente) {
        super(servicio, oyente, new ModeloTablaLibros());
        construirInterfaz();
    }

    @Override
    protected String getNombreEntidad() {
        return "libro";
    }

    // ---------------------------------------------------------------- formulario

    @Override
    protected JPanel construirFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(Estilo.borde("Datos del libro"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;

        spnAnio.setEditor(new JSpinner.NumberEditor(spnAnio, "#"));
        spnPaginas.setEditor(new JSpinner.NumberEditor(spnPaginas, "#"));
        cmbAutor.setToolTipText("Si el autor no aparece, créelo primero en la pestaña Autores");

        int fila = 0;
        fila = agregarFila(panel, c, fila, "ID:", lblId);
        fila = agregarFila(panel, c, fila, "Título *:", txtTitulo);
        fila = agregarFila(panel, c, fila, "Autor *:", cmbAutor);
        fila = agregarFila(panel, c, fila, "ISBN:", txtIsbn);
        JPanel numeros = new JPanel(new GridLayout(1, 4, 6, 0));
        numeros.add(spnAnio);
        numeros.add(new JLabel("Páginas *:", JLabel.RIGHT));
        numeros.add(spnPaginas);
        fila = agregarFila(panel, c, fila, "Año *:", numeros);

        // Radio buttons de género
        JPanel generos = new JPanel(new GridLayout(0, 2, 4, 0));
        generos.setBorder(BorderFactory.createTitledBorder("Género *"));
        for (Genero g : Genero.values()) {
            JRadioButton radio = new JRadioButton(g.getNombreVisible());
            grupoGeneros.add(radio);
            radiosGenero.put(g, radio);
            generos.add(radio);
        }
        c.gridx = 0;
        c.gridy = fila++;
        c.gridwidth = 2;
        panel.add(generos, c);

        // Text area de descripción
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);
        JScrollPane scrollDesc = new JScrollPane(txtDescripcion);
        scrollDesc.setBorder(BorderFactory.createTitledBorder("Descripción / sinopsis"));
        c.gridy = fila;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;
        panel.add(scrollDesc, c);
        return panel;
    }

    private int agregarFila(JPanel panel, GridBagConstraints c, int fila, String etiqueta, JComponent campo) {
        c.gridy = fila;
        c.gridx = 0;
        c.gridwidth = 1;
        c.weightx = 0;
        c.weighty = 0;
        panel.add(new JLabel(etiqueta), c);
        c.gridx = 1;
        c.weightx = 1;
        panel.add(campo, c);
        return fila + 1;
    }

    // ------------------------------------------------------------------ búsqueda

    @Override
    protected JPanel construirBusqueda() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(Estilo.borde("Buscar y filtrar libros"));
        JPanel campos = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        campos.add(new JLabel("Título:"));
        campos.add(txtBuscarTitulo);
        campos.add(new JLabel("Autor:"));
        campos.add(txtBuscarAutor);
        campos.add(new JLabel("Género:"));
        cmbBuscarGenero.addItem(TODOS);
        for (Genero g : Genero.values()) {
            cmbBuscarGenero.addItem(g);
        }
        campos.add(cmbBuscarGenero);
        JButton btnQuitar = Estilo.boton("Quitar filtros", Estilo.AZUL, "Muestra todos los libros");
        campos.add(btnQuitar);
        panel.add(campos, BorderLayout.CENTER);

        // La búsqueda se aplica mientras el usuario escribe
        DocumentListener alEscribir = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refrescar(); }
            @Override public void removeUpdate(DocumentEvent e) { refrescar(); }
            @Override public void changedUpdate(DocumentEvent e) { refrescar(); }
        };
        txtBuscarTitulo.getDocument().addDocumentListener(alEscribir);
        txtBuscarAutor.getDocument().addDocumentListener(alEscribir);
        cmbBuscarGenero.addActionListener(e -> refrescar());
        btnQuitar.addActionListener(e -> quitarFiltros());
        return panel;
    }

    public void quitarFiltros() {
        txtBuscarTitulo.setText("");
        txtBuscarAutor.setText("");
        cmbBuscarGenero.setSelectedIndex(0);
    }

    /** Coloca el cursor en el campo de búsqueda por título. */
    public void enfocarBusqueda() {
        txtBuscarTitulo.requestFocusInWindow();
    }

    /** Permite aplicar un filtro desde fuera del panel (ej. desde el menú). */
    public void aplicarFiltro(String titulo, String autor, Genero genero) {
        txtBuscarTitulo.setText(titulo == null ? "" : titulo);
        txtBuscarAutor.setText(autor == null ? "" : autor);
        if (genero == null) {
            cmbBuscarGenero.setSelectedIndex(0);
        } else {
            cmbBuscarGenero.setSelectedItem(genero);
        }
    }

    @Override
    public void refrescar() {
        // Se actualiza la lista de autores del combo, conservando la selección
        Object autorElegido = cmbAutor.getSelectedItem();
        List<Autor> autores = servicio.listarAutores();
        cmbAutor.setModel(new DefaultComboBoxModel<>(autores.toArray(new Autor[0])));
        cmbAutor.setSelectedItem(autores.contains(autorElegido) ? autorElegido : null);

        Object g = cmbBuscarGenero.getSelectedItem();
        Genero genero = g instanceof Genero ? (Genero) g : null;
        FiltroLibro filtro = servicio.crearFiltro(txtBuscarTitulo.getText(), txtBuscarAutor.getText(), genero);
        List<Libro> resultado = servicio.buscarLibros(filtro);
        modeloTabla.setDatos(resultado);
        lblContador.setText("Mostrando " + resultado.size() + " de " + servicio.listarLibros().size() + " libros");
    }

    // ---------------------------------------------------------- datos <-> pantalla

    @Override
    protected void limpiarCampos() {
        lblId.setText("(se asigna al guardar)");
        txtTitulo.setText("");
        cmbAutor.setSelectedItem(null);
        txtIsbn.setText("");
        spnAnio.setValue(Year.now().getValue());
        spnPaginas.setValue(100);
        grupoGeneros.clearSelection();
        txtDescripcion.setText("");
    }

    @Override
    protected void mostrarEnFormulario(Libro l) {
        lblId.setText(String.valueOf(l.getId()));
        txtTitulo.setText(l.getTitulo());
        cmbAutor.setSelectedItem(l.getAutor());
        txtIsbn.setText(l.getIsbn());
        spnAnio.setValue(l.getAnioPublicacion());
        spnPaginas.setValue(l.getPaginas());
        grupoGeneros.clearSelection();
        if (l.getGenero() != null) {
            radiosGenero.get(l.getGenero()).setSelected(true);
        }
        txtDescripcion.setText(l.getDescripcion());
        txtDescripcion.setCaretPosition(0);
    }

    @Override
    protected Libro leerFormulario() throws ValidacionException {
        try {
            spnAnio.commitEdit();
            spnPaginas.commitEdit();
        } catch (java.text.ParseException e) {
            throw new ValidacionException("El año y las páginas deben ser números válidos.");
        }
        Genero genero = null;
        for (Map.Entry<Genero, JRadioButton> e : radiosGenero.entrySet()) {
            if (e.getValue().isSelected()) {
                genero = e.getKey();
            }
        }
        Libro l = new Libro(txtTitulo.getText().trim(), txtIsbn.getText().trim(),
                (Integer) spnAnio.getValue(), (Integer) spnPaginas.getValue(),
                genero, (Autor) cmbAutor.getSelectedItem(), txtDescripcion.getText().trim());
        if (seleccionado != null) {
            l.setId(seleccionado.getId());
        }
        return l;
    }

    @Override
    protected Libro guardarEnServicio(Libro libro) throws ValidacionException {
        return servicio.guardarLibro(libro);
    }

    @Override
    protected boolean eliminarEnServicio(Libro libro) {
        if (confirmar("¿Desea eliminar el libro \"" + libro.getTitulo() + "\"?\nEsta acción no se puede deshacer.")) {
            servicio.eliminarLibro(libro);
            return true;
        }
        return false;
    }

    @Override
    protected String describir(Libro libro) {
        return libro.getResumen();
    }
}
