package biblioteca.vista;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.TableRowSorter;

import biblioteca.servicio.BibliotecaServicio;
import biblioteca.servicio.ValidacionException;

/**
 * Panel abstracto con la estructura común a las pestañas "Libros" y "Autores":
 * <ul>
 *   <li>a la izquierda, un formulario con botones Nuevo / Guardar / Eliminar / Limpiar;</li>
 *   <li>a la derecha, un panel de búsqueda y una tabla con los registros.</li>
 * </ul>
 * Usa el patrón <i>Template Method</i>: esta clase arma la pantalla y las
 * subclases ({@link PanelLibros}, {@link PanelAutores}) completan las partes específicas.
 *
 * @param <T> tipo de objeto que administra el panel
 */
public abstract class PanelBase<T> extends JPanel {

    private static final long serialVersionUID = 1L;

    protected final transient BibliotecaServicio servicio;
    protected final transient OyenteCambios oyente;
    protected final ModeloTablaBase<T> modeloTabla;
    protected final JTable tabla;
    protected final JLabel lblContador = new JLabel();
    protected final JLabel lblModo = new JLabel();

    protected final JButton btnNuevo = Estilo.boton("Nuevo", Estilo.AZUL, "Limpia el formulario para crear un registro nuevo");
    protected final JButton btnGuardar = Estilo.boton("Guardar", Estilo.VERDE, "Guarda el registro (crea o actualiza)");
    protected final JButton btnEliminar = Estilo.boton("Eliminar", Estilo.ROJO, "Elimina el registro seleccionado");
    protected final JButton btnLimpiar = Estilo.boton("Limpiar", Estilo.AZUL, "Borra los campos del formulario");

    /** Objeto que se está editando, o null si se está creando uno nuevo. */
    protected T seleccionado;

    protected PanelBase(BibliotecaServicio servicio, OyenteCambios oyente, ModeloTablaBase<T> modeloTabla) {
        this.servicio = servicio;
        this.oyente = oyente;
        this.modeloTabla = modeloTabla;
        this.tabla = new JTable(modeloTabla);
    }

    // ---------------------------------------------------------- métodos abstractos

    /** Nombre del tipo de registro, en singular (ej. "libro"). */
    protected abstract String getNombreEntidad();

    /** Construye el formulario de datos. */
    protected abstract JPanel construirFormulario();

    /** Construye el panel de búsqueda que va sobre la tabla. */
    protected abstract JPanel construirBusqueda();

    /** Muestra en el formulario los datos del objeto. */
    protected abstract void mostrarEnFormulario(T objeto);

    /** Lee el formulario y crea un objeto con esos datos. */
    protected abstract T leerFormulario() throws ValidacionException;

    /** Envía el objeto al servicio para guardarlo. */
    protected abstract T guardarEnServicio(T objeto) throws ValidacionException;

    /** Elimina el objeto (después de pedir confirmación). */
    protected abstract boolean eliminarEnServicio(T objeto);

    /** Vacía los campos del formulario. */
    protected abstract void limpiarCampos();

    /** Vuelve a cargar la tabla aplicando el filtro de búsqueda actual. */
    public abstract void refrescar();

    /** Texto descriptivo del objeto para los mensajes. */
    protected abstract String describir(T objeto);

    // ------------------------------------------------------------- construcción

    /** Arma la pantalla. Las subclases lo llaman al final de su constructor. */
    protected final void construirInterfaz() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Formulario + botones (izquierda)
        JPanel izquierda = new JPanel(new BorderLayout(5, 5));
        lblModo.setFont(Estilo.NEGRITA);
        lblModo.setBorder(BorderFactory.createEmptyBorder(0, 4, 4, 0));
        izquierda.add(lblModo, BorderLayout.NORTH);
        izquierda.add(construirFormulario(), BorderLayout.CENTER);
        JPanel botones = new JPanel(new GridLayout(1, 4, 6, 0));
        botones.add(btnNuevo);
        botones.add(btnGuardar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);
        izquierda.add(botones, BorderLayout.SOUTH);
        izquierda.setPreferredSize(new Dimension(420, 0));
        add(izquierda, BorderLayout.WEST);

        // Búsqueda + tabla (centro)
        JPanel centro = new JPanel(new BorderLayout(5, 5));
        centro.add(construirBusqueda(), BorderLayout.NORTH);
        configurarTabla();
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(Estilo.borde("Listado de " + getNombreEntidad() + "s"));
        centro.add(scroll, BorderLayout.CENTER);
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pie.add(lblContador);
        centro.add(pie, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        // Eventos
        btnNuevo.addActionListener(e -> nuevo());
        btnLimpiar.addActionListener(e -> nuevo());
        btnGuardar.addActionListener(e -> guardar());
        btnEliminar.addActionListener(e -> eliminar());
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarFilaDeTabla();
            }
        });

        nuevo();
        refrescar();
    }

    private void configurarTabla() {
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(24);
        tabla.setAutoCreateRowSorter(false);
        tabla.setRowSorter(new TableRowSorter<>(modeloTabla));
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setFillsViewportHeight(true);
        int[] anchos = modeloTabla.getAnchosColumnas();
        if (anchos != null) {
            for (int i = 0; i < anchos.length; i++) {
                tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
            }
        }
    }

    // ------------------------------------------------------------------ acciones

    /** Prepara el formulario para crear un registro nuevo. */
    public void nuevo() {
        seleccionado = null;
        tabla.clearSelection();
        limpiarCampos();
        lblModo.setText("Modo: nuevo " + getNombreEntidad());
        lblModo.setForeground(Estilo.VERDE);
        btnEliminar.setEnabled(false);
    }

    /** Guarda el registro del formulario (crea o actualiza). */
    public void guardar() {
        try {
            boolean esNuevo = seleccionado == null;
            T objeto = guardarEnServicio(leerFormulario());
            oyente.datosCambiados();
            oyente.mostrarEstado((esNuevo ? "Creado: " : "Actualizado: ") + describir(objeto));
            seleccionarEnTabla(objeto);
        } catch (ValidacionException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Datos incompletos o inválidos", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Elimina el registro seleccionado. */
    public void eliminar() {
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un " + getNombreEntidad() + " en la tabla.",
                    "Nada seleccionado", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        T objeto = seleccionado;
        if (eliminarEnServicio(objeto)) {
            nuevo();
            oyente.datosCambiados();
            oyente.mostrarEstado("Eliminado: " + describir(objeto));
        }
    }

    private void seleccionarFilaDeTabla() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) {
            return;
        }
        int filaModelo = tabla.convertRowIndexToModel(filaVista);
        seleccionado = modeloTabla.getObjeto(filaModelo);
        mostrarEnFormulario(seleccionado);
        lblModo.setText("Modo: editando " + getNombreEntidad() + " #" + idDe(seleccionado));
        lblModo.setForeground(Estilo.AZUL);
        btnEliminar.setEnabled(true);
    }

    /** Selecciona en la tabla la fila del objeto indicado (si está visible). */
    public void seleccionarEnTabla(T objeto) {
        int filaModelo = modeloTabla.indiceDe(objeto);
        if (filaModelo >= 0) {
            int filaVista = tabla.convertRowIndexToView(filaModelo);
            if (filaVista >= 0) {
                tabla.setRowSelectionInterval(filaVista, filaVista);
                tabla.scrollRectToVisible(tabla.getCellRect(filaVista, 0, true));
                return;
            }
        }
        nuevo();
    }

    private String idDe(T objeto) {
        Object id = modeloTabla.getValueAt(modeloTabla.indiceDe(objeto), 0);
        return String.valueOf(id);
    }

    /** Pide confirmación al usuario con un diálogo Sí/No. */
    protected boolean confirmar(String mensaje) {
        return JOptionPane.showConfirmDialog(this, mensaje, "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Convierte el texto de un campo numérico en entero o lanza una excepción clara. */
    protected int leerEntero(String texto, String campo) throws ValidacionException {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo \"" + campo + "\" debe ser un número entero.");
        }
    }
}
