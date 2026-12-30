package biblioteca.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.Year;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import biblioteca.modelo.Autor;
import biblioteca.modelo.Libro;
import biblioteca.servicio.BibliotecaServicio;
import biblioteca.servicio.FiltroPorAutor;
import biblioteca.servicio.ValidacionException;

/**
 * Pestaña de administración de autores. Hereda de {@link PanelBase}.
 * Muestra además la lista de libros del autor seleccionado.
 */
public class PanelAutores extends PanelBase<Autor> {

    private static final long serialVersionUID = 1L;

    private static final String[] NACIONALIDADES = {
        "", "Argentina", "Británica", "Chilena", "Colombiana", "Española", "Estadounidense",
        "Francesa", "Mexicana", "Nicaragüense", "Peruana", "Rusa", "Venezolana"
    };

    private final JLabel lblId = new JLabel();
    private final JTextField txtNombre = new JTextField();
    private final JTextField txtApellido = new JTextField();
    private final JComboBox<String> cmbNacionalidad = new JComboBox<>(NACIONALIDADES);
    private final JSpinner spnAnio = new JSpinner(new SpinnerNumberModel(1950, 0, Year.now().getValue(), 1));
    private final JTextArea txtBiografia = new JTextArea(5, 20);
    private final DefaultListModel<String> modeloLibros = new DefaultListModel<>();
    private final JList<String> lstLibros = new JList<>(modeloLibros);

    private final JTextField txtBuscar = new JTextField(22);

    public PanelAutores(BibliotecaServicio servicio, OyenteCambios oyente) {
        super(servicio, oyente, new ModeloTablaAutores(servicio::contarLibrosDe));
        construirInterfaz();
    }

    @Override
    protected String getNombreEntidad() {
        return "autor";
    }

    @Override
    protected JPanel construirFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(Estilo.borde("Datos del autor"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;

        cmbNacionalidad.setEditable(true);
        spnAnio.setEditor(new JSpinner.NumberEditor(spnAnio, "#"));

        int fila = 0;
        fila = agregarFila(panel, c, fila, "ID:", lblId);
        fila = agregarFila(panel, c, fila, "Nombre *:", txtNombre);
        fila = agregarFila(panel, c, fila, "Apellido *:", txtApellido);
        fila = agregarFila(panel, c, fila, "Nacionalidad:", cmbNacionalidad);
        fila = agregarFila(panel, c, fila, "Año de nacimiento:", spnAnio);

        txtBiografia.setLineWrap(true);
        txtBiografia.setWrapStyleWord(true);
        JScrollPane scrollBio = new JScrollPane(txtBiografia);
        scrollBio.setBorder(BorderFactory.createTitledBorder("Biografía"));
        c.gridx = 0;
        c.gridy = fila++;
        c.gridwidth = 2;
        c.weighty = 0.6;
        c.fill = GridBagConstraints.BOTH;
        panel.add(scrollBio, c);

        lstLibros.setVisibleRowCount(5);
        JScrollPane scrollLibros = new JScrollPane(lstLibros);
        scrollLibros.setBorder(BorderFactory.createTitledBorder("Libros de este autor"));
        c.gridy = fila;
        c.weighty = 0.4;
        panel.add(scrollLibros, c);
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

    @Override
    protected JPanel construirBusqueda() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(Estilo.borde("Buscar autores"));
        JPanel campos = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        campos.add(new JLabel("Nombre o nacionalidad:"));
        campos.add(txtBuscar);
        JButton btnQuitar = Estilo.boton("Quitar filtro", Estilo.AZUL, "Muestra todos los autores");
        campos.add(btnQuitar);
        panel.add(campos, BorderLayout.CENTER);
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refrescar(); }
            @Override public void removeUpdate(DocumentEvent e) { refrescar(); }
            @Override public void changedUpdate(DocumentEvent e) { refrescar(); }
        });
        btnQuitar.addActionListener(e -> txtBuscar.setText(""));
        return panel;
    }

    @Override
    public void refrescar() {
        List<Autor> resultado = servicio.buscarAutores(txtBuscar.getText());
        resultado.sort((a, b) -> a.getApellido().compareToIgnoreCase(b.getApellido()));
        modeloTabla.setDatos(resultado);
        lblContador.setText("Mostrando " + resultado.size() + " de " + servicio.listarAutores().size() + " autores");
    }

    @Override
    protected void limpiarCampos() {
        lblId.setText("(se asigna al guardar)");
        txtNombre.setText("");
        txtApellido.setText("");
        cmbNacionalidad.setSelectedItem("");
        spnAnio.setValue(1950);
        txtBiografia.setText("");
        modeloLibros.clear();
    }

    @Override
    protected void mostrarEnFormulario(Autor a) {
        lblId.setText(String.valueOf(a.getId()));
        txtNombre.setText(a.getNombre());
        txtApellido.setText(a.getApellido());
        cmbNacionalidad.setSelectedItem(a.getNacionalidad());
        spnAnio.setValue(a.getAnioNacimiento());
        txtBiografia.setText(a.getBiografia());
        txtBiografia.setCaretPosition(0);
        modeloLibros.clear();
        // Reutiliza el filtro por autor (polimorfismo con FiltroLibro)
        for (Libro l : servicio.buscarLibros(new FiltroPorAutor(a.getNombreCompleto()))) {
            modeloLibros.addElement(l.getTitulo() + " (" + l.getAnioPublicacion() + ")");
        }
        if (modeloLibros.isEmpty()) {
            modeloLibros.addElement("(sin libros registrados)");
        }
    }

    @Override
    protected Autor leerFormulario() throws ValidacionException {
        try {
            spnAnio.commitEdit();
        } catch (java.text.ParseException e) {
            throw new ValidacionException("El año de nacimiento debe ser un número válido.");
        }
        Object nac = cmbNacionalidad.getEditor().getItem();
        Autor a = new Autor(txtNombre.getText().trim(), txtApellido.getText().trim(),
                nac == null ? "" : nac.toString().trim(), (Integer) spnAnio.getValue(),
                txtBiografia.getText().trim());
        if (seleccionado != null) {
            a.setId(seleccionado.getId());
        }
        return a;
    }

    @Override
    protected Autor guardarEnServicio(Autor autor) throws ValidacionException {
        return servicio.guardarAutor(autor);
    }

    @Override
    protected boolean eliminarEnServicio(Autor autor) {
        int libros = servicio.contarLibrosDe(autor);
        String mensaje = "¿Desea eliminar al autor " + autor.getNombreCompleto() + "?";
        if (libros > 0) {
            mensaje += "\n\nATENCIÓN: también se eliminarán sus " + libros + " libro(s) registrados.";
        }
        if (confirmar(mensaje)) {
            servicio.eliminarAutor(autor);
            return true;
        }
        return false;
    }

    @Override
    protected String describir(Autor autor) {
        return autor.getResumen();
    }
}
