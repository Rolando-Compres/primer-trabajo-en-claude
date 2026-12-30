package agenda.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;

import agenda.datos.EventoDAO;
import agenda.modelo.Categoria;
import agenda.modelo.Evento;

/**
 * Ventana principal de la Agenda Electrónica.
 * <ul>
 *   <li>Menú <b>Acciones</b>: Guardar, Actualizar, Borrar y Buscar.</li>
 *   <li>Menú <b>Información</b>: Perfil del estudiante.</li>
 *   <li>Formulario para escribir los datos del evento.</li>
 *   <li>Tabla (JTable) con los eventos guardados en la base de datos.</li>
 * </ul>
 */
public class VentanaAgenda extends JFrame {

    private static final long serialVersionUID = 1L;

    public static final Color COLOR_PRINCIPAL = new Color(0, 92, 117);
    public static final Color COLOR_ACENTO = new Color(255, 167, 38);
    private static final Color VERDE = new Color(46, 125, 50);
    private static final Color ROJO = new Color(183, 28, 28);

    private final transient EventoDAO dao;

    // Formulario
    private final JLabel lblId = new JLabel();
    private final JTextField txtTitulo = new JTextField(20);
    private final JSpinner spnFecha = crearSpinnerFecha();
    private final JSpinner spnHora = crearSpinnerHora();
    private final JTextField txtLugar = new JTextField(20);
    private final JComboBox<Categoria> cmbCategoria = new JComboBox<>(Categoria.values());
    private final JTextArea txtDescripcion = new JTextArea(6, 20);
    private final JLabel lblModo = new JLabel();

    // Búsqueda
    private final JTextField txtBuscar = new JTextField(16);
    private final JCheckBox chkFechas = new JCheckBox("Entre fechas:");
    private final JSpinner spnDesde = crearSpinnerFecha();
    private final JSpinner spnHasta = crearSpinnerFecha();
    private final JComboBox<Object> cmbBuscarCategoria = new JComboBox<>();

    // Tabla
    private final ModeloTablaEventos modelo = new ModeloTablaEventos();
    private final JTable tabla = new JTable(modelo);
    private final JLabel lblContador = new JLabel();
    private final JLabel lblEstado = new JLabel("Listo.");

    /** Evento seleccionado en la tabla (null si se está escribiendo uno nuevo). */
    private Evento seleccionado;

    public VentanaAgenda(EventoDAO dao) {
        super("Agenda Electrónica - Tarea Programación 1 BD");
        this.dao = dao;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setJMenuBar(crearMenu());

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(crearEncabezado(), BorderLayout.NORTH);
        JPanel centro = new JPanel(new BorderLayout(10, 10));
        centro.setBorder(BorderFactory.createEmptyBorder(10, 10, 6, 10));
        centro.add(crearFormulario(), BorderLayout.WEST);
        centro.add(crearPanelTabla(), BorderLayout.CENTER);
        getContentPane().add(centro, BorderLayout.CENTER);
        getContentPane().add(crearBarraEstado(), BorderLayout.SOUTH);

        setSize(1180, 680);
        setMinimumSize(new Dimension(1050, 600));
        setLocationRelativeTo(null);

        limpiarFormulario();
        mostrarTodos();
    }

    // =========================================================== MENÚ

    private JMenuBar crearMenu() {
        JMenuBar barra = new JMenuBar();

        JMenu acciones = new JMenu("Acciones");
        acciones.setMnemonic(KeyEvent.VK_A);
        acciones.add(itemMenu("Guardar", KeyEvent.VK_G, e -> guardar()));
        acciones.add(itemMenu("Actualizar", KeyEvent.VK_U, e -> actualizar()));
        acciones.add(itemMenu("Borrar", KeyEvent.VK_B, e -> borrar()));
        acciones.add(itemMenu("Buscar", KeyEvent.VK_F, e -> buscarDesdeMenu()));
        acciones.addSeparator();
        acciones.add(itemMenu("Nuevo evento (limpiar)", KeyEvent.VK_N, e -> limpiarFormulario()));
        acciones.add(itemMenu("Mostrar todos", KeyEvent.VK_T, e -> quitarFiltros()));
        acciones.addSeparator();
        acciones.add(itemMenu("Salir", KeyEvent.VK_Q, e -> dispose()));

        JMenu informacion = new JMenu("Información");
        informacion.setMnemonic(KeyEvent.VK_I);
        JMenuItem perfil = new JMenuItem("Perfil del estudiante");
        perfil.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        perfil.addActionListener(e -> new DialogoPerfil(this).setVisible(true));
        informacion.add(perfil);

        barra.add(acciones);
        barra.add(informacion);
        return barra;
    }

    private JMenuItem itemMenu(String texto, int tecla, java.awt.event.ActionListener accion) {
        JMenuItem item = new JMenuItem(texto);
        item.setAccelerator(KeyStroke.getKeyStroke(tecla, InputEvent.CTRL_DOWN_MASK));
        item.addActionListener(accion);
        return item;
    }

    // ===================================================== COMPONENTES

    private JPanel crearEncabezado() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(COLOR_PRINCIPAL);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel titulo = new JLabel("Agenda Electrónica");
        titulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        titulo.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Guarde, actualice, borre y busque sus eventos. Los datos se guardan en una base de datos SQLite.");
        sub.setForeground(new Color(200, 230, 238));
        panel.add(titulo, BorderLayout.NORTH);
        panel.add(sub, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearFormulario() {
        JPanel contenedor = new JPanel(new BorderLayout(5, 5));
        contenedor.setPreferredSize(new Dimension(390, 0));
        lblModo.setFont(lblModo.getFont().deriveFont(Font.BOLD));
        contenedor.add(lblModo, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(borde("Datos del evento"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;
        int f = 0;
        f = fila(form, c, f, "ID:", lblId);
        f = fila(form, c, f, "Título *:", txtTitulo);
        JPanel fechaHora = new JPanel(new GridLayout(1, 3, 6, 0));
        fechaHora.add(spnFecha);
        fechaHora.add(new JLabel("Hora *:", JLabel.RIGHT));
        fechaHora.add(spnHora);
        f = fila(form, c, f, "Fecha *:", fechaHora);
        f = fila(form, c, f, "Lugar:", txtLugar);
        f = fila(form, c, f, "Categoría:", cmbCategoria);

        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(txtDescripcion);
        scroll.setBorder(BorderFactory.createTitledBorder("Descripción / notas"));
        c.gridx = 0;
        c.gridy = f;
        c.gridwidth = 2;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;
        form.add(scroll, c);
        contenedor.add(form, BorderLayout.CENTER);

        JButton btnGuardar = boton("Guardar", VERDE, "Guarda un evento nuevo en la base de datos");
        JButton btnActualizar = boton("Actualizar", COLOR_PRINCIPAL, "Modifica el evento seleccionado");
        JButton btnBorrar = boton("Borrar", ROJO, "Borra el evento seleccionado");
        JButton btnLimpiar = boton("Limpiar", Color.DARK_GRAY, "Limpia el formulario para un evento nuevo");
        btnGuardar.addActionListener(e -> guardar());
        btnActualizar.addActionListener(e -> actualizar());
        btnBorrar.addActionListener(e -> borrar());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        JPanel botones = new JPanel(new GridLayout(1, 4, 6, 0));
        botones.add(btnGuardar);
        botones.add(btnActualizar);
        botones.add(btnBorrar);
        botones.add(btnLimpiar);
        contenedor.add(botones, BorderLayout.SOUTH);
        return contenedor;
    }

    private JPanel crearPanelTabla() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // ---- Búsqueda (dos filas: texto/categoría/botones y rango de fechas)
        JPanel busqueda = new JPanel(new GridLayout(2, 1, 0, 0));
        busqueda.setBorder(borde("Buscar eventos"));
        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        fila1.add(new JLabel("Texto:"));
        txtBuscar.setToolTipText("Busca en el título, el lugar y la descripción");
        fila1.add(txtBuscar);
        fila1.add(new JLabel("Categoría:"));
        cmbBuscarCategoria.addItem("Todas");
        for (Categoria cat : Categoria.values()) {
            cmbBuscarCategoria.addItem(cat);
        }
        fila1.add(cmbBuscarCategoria);
        JButton btnBuscar = boton("Buscar", COLOR_PRINCIPAL, "Busca en la base de datos con los filtros indicados");
        JButton btnTodos = boton("Mostrar todos", Color.DARK_GRAY, "Quita los filtros");
        fila1.add(btnBuscar);
        fila1.add(btnTodos);
        fila2.add(chkFechas);
        fila2.add(spnDesde);
        fila2.add(new JLabel("hasta"));
        fila2.add(spnHasta);
        busqueda.add(fila1);
        busqueda.add(fila2);
        spnDesde.setEnabled(false);
        spnHasta.setEnabled(false);
        spnHasta.setValue(aDate(LocalDate.now().plusMonths(1)));
        chkFechas.addActionListener(e -> {
            spnDesde.setEnabled(chkFechas.isSelected());
            spnHasta.setEnabled(chkFechas.isSelected());
        });
        btnBuscar.addActionListener(e -> buscar());
        btnTodos.addActionListener(e -> quitarFiltros());
        txtBuscar.addActionListener(e -> buscar()); // Enter en el campo de texto
        panel.add(busqueda, BorderLayout.NORTH);

        // ---- Tabla
        tabla.setRowHeight(24);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowSorter(new TableRowSorter<>(modelo));
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setFillsViewportHeight(true);
        int[] anchos = {40, 85, 55, 230, 170, 85, 70};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        tabla.getColumnModel().getColumn(6).setCellRenderer(new RenderEstado());
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarSeleccion();
            }
        });
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(borde("Eventos agendados"));
        panel.add(scroll, BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pie.add(lblContador);
        panel.add(pie, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearBarraEstado() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        panel.add(lblEstado, BorderLayout.WEST);
        JLabel bd = new JLabel("Base de datos: agenda.db (SQLite)");
        bd.setForeground(Color.GRAY);
        panel.add(bd, BorderLayout.EAST);
        return panel;
    }

    // ========================================================= ACCIONES

    /** Acciones > Guardar: inserta un evento nuevo (INSERT). */
    public void guardar() {
        Evento e = leerFormulario();
        if (e == null) {
            return;
        }
        try {
            dao.guardar(e);
            recargarTabla();
            seleccionarEnTabla(e.getId());
            estado("Evento guardado: " + e);
        } catch (SQLException ex) {
            errorBD(ex);
        }
    }

    /** Acciones > Actualizar: modifica el evento seleccionado (UPDATE). */
    public void actualizar() {
        if (seleccionado == null) {
            aviso("Primero seleccione en la tabla el evento que desea actualizar.");
            return;
        }
        Evento e = leerFormulario();
        if (e == null) {
            return;
        }
        e.setId(seleccionado.getId());
        try {
            if (dao.actualizar(e)) {
                recargarTabla();
                seleccionarEnTabla(e.getId());
                estado("Evento actualizado: " + e);
            } else {
                aviso("El evento ya no existe en la base de datos.");
            }
        } catch (SQLException ex) {
            errorBD(ex);
        }
    }

    /** Acciones > Borrar: elimina el evento seleccionado (DELETE). */
    public void borrar() {
        if (seleccionado == null) {
            aviso("Primero seleccione en la tabla el evento que desea borrar.");
            return;
        }
        int r = JOptionPane.showConfirmDialog(this,
                "¿Desea borrar el evento \"" + seleccionado.getTitulo() + "\"?\nEsta acción no se puede deshacer.",
                "Confirmar borrado", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        Evento borrado = seleccionado;
        try {
            dao.borrar(borrado.getId());
            limpiarFormulario();
            recargarTabla();
            estado("Evento borrado: " + borrado);
        } catch (SQLException ex) {
            errorBD(ex);
        }
    }

    /** Acciones > Buscar: si no hay filtros, pide el texto a buscar. */
    public void buscarDesdeMenu() {
        if (txtBuscar.getText().isBlank() && !chkFechas.isSelected()
                && cmbBuscarCategoria.getSelectedIndex() == 0) {
            String texto = JOptionPane.showInputDialog(this,
                    "Escriba lo que desea buscar (título, lugar o descripción):",
                    "Buscar eventos", JOptionPane.QUESTION_MESSAGE);
            if (texto == null) {
                return;
            }
            txtBuscar.setText(texto);
        }
        buscar();
    }

    /** Busca en la base de datos con los filtros del panel (SELECT ... WHERE). */
    public void buscar() {
        LocalDate desde = chkFechas.isSelected() ? aLocalDate((Date) spnDesde.getValue()) : null;
        LocalDate hasta = chkFechas.isSelected() ? aLocalDate((Date) spnHasta.getValue()) : null;
        if (desde != null && hasta.isBefore(desde)) {
            aviso("La fecha final no puede ser anterior a la fecha inicial.");
            return;
        }
        Object cat = cmbBuscarCategoria.getSelectedItem();
        Categoria categoria = cat instanceof Categoria ? (Categoria) cat : null;
        try {
            List<Evento> resultado = dao.buscar(txtBuscar.getText(), desde, hasta, categoria);
            modelo.setEventos(resultado);
            actualizarContador(resultado.size());
            limpiarFormulario();
            estado(resultado.isEmpty() ? "La búsqueda no encontró eventos."
                    : "Búsqueda: se encontraron " + resultado.size() + " evento(s).");
        } catch (SQLException ex) {
            errorBD(ex);
        }
    }

    public void quitarFiltros() {
        txtBuscar.setText("");
        chkFechas.setSelected(false);
        spnDesde.setEnabled(false);
        spnHasta.setEnabled(false);
        cmbBuscarCategoria.setSelectedIndex(0);
        limpiarFormulario();
        mostrarTodos();
    }

    private void mostrarTodos() {
        try {
            List<Evento> todos = dao.listarTodos();
            modelo.setEventos(todos);
            actualizarContador(todos.size());
            estado("Se muestran todos los eventos.");
        } catch (SQLException ex) {
            errorBD(ex);
        }
    }

    /** Vuelve a ejecutar la consulta actual (con los filtros que haya). */
    private void recargarTabla() throws SQLException {
        LocalDate desde = chkFechas.isSelected() ? aLocalDate((Date) spnDesde.getValue()) : null;
        LocalDate hasta = chkFechas.isSelected() ? aLocalDate((Date) spnHasta.getValue()) : null;
        Object cat = cmbBuscarCategoria.getSelectedItem();
        List<Evento> lista = dao.buscar(txtBuscar.getText(), desde, hasta,
                cat instanceof Categoria ? (Categoria) cat : null);
        modelo.setEventos(lista);
        actualizarContador(lista.size());
    }

    private void actualizarContador(int mostrados) {
        try {
            lblContador.setText("Mostrando " + mostrados + " de " + dao.contar() + " eventos");
        } catch (SQLException ex) {
            lblContador.setText("Mostrando " + mostrados + " eventos");
        }
    }

    // ================================================ FORMULARIO <-> DATOS

    /** Lee y valida el formulario. Devuelve null si falta algún dato. */
    private Evento leerFormulario() {
        String titulo = txtTitulo.getText().trim();
        if (titulo.isEmpty()) {
            aviso("El título del evento es obligatorio.");
            txtTitulo.requestFocusInWindow();
            return null;
        }
        try {
            spnFecha.commitEdit();
            spnHora.commitEdit();
        } catch (java.text.ParseException ex) {
            aviso("Revise la fecha (dd/mm/aaaa) y la hora (hh:mm).");
            return null;
        }
        LocalDate fecha = aLocalDate((Date) spnFecha.getValue());
        LocalTime hora = ((Date) spnHora.getValue()).toInstant()
                .atZone(ZoneId.systemDefault()).toLocalTime().withSecond(0).withNano(0);
        return new Evento(titulo, fecha, hora, txtLugar.getText().trim(),
                (Categoria) cmbCategoria.getSelectedItem(), txtDescripcion.getText().trim());
    }

    private void cargarSeleccion() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) {
            return;
        }
        seleccionado = modelo.getEvento(tabla.convertRowIndexToModel(filaVista));
        lblId.setText(String.valueOf(seleccionado.getId()));
        txtTitulo.setText(seleccionado.getTitulo());
        spnFecha.setValue(aDate(seleccionado.getFecha()));
        spnHora.setValue(Date.from(seleccionado.getHora().atDate(LocalDate.now())
                .atZone(ZoneId.systemDefault()).toInstant()));
        txtLugar.setText(seleccionado.getLugar());
        cmbCategoria.setSelectedItem(seleccionado.getCategoria());
        txtDescripcion.setText(seleccionado.getDescripcion());
        txtDescripcion.setCaretPosition(0);
        lblModo.setText("Evento seleccionado #" + seleccionado.getId() + " (puede Actualizar o Borrar)");
        lblModo.setForeground(COLOR_PRINCIPAL);
    }

    public void limpiarFormulario() {
        seleccionado = null;
        tabla.clearSelection();
        lblId.setText("(automático)");
        txtTitulo.setText("");
        spnFecha.setValue(aDate(LocalDate.now()));
        spnHora.setValue(Date.from(LocalTime.of(9, 0).atDate(LocalDate.now())
                .atZone(ZoneId.systemDefault()).toInstant()));
        txtLugar.setText("");
        cmbCategoria.setSelectedIndex(0);
        txtDescripcion.setText("");
        lblModo.setText("Nuevo evento (escriba los datos y presione Guardar)");
        lblModo.setForeground(VERDE);
    }

    private void seleccionarEnTabla(int id) {
        int filaModelo = modelo.buscarFila(id);
        if (filaModelo >= 0) {
            int filaVista = tabla.convertRowIndexToView(filaModelo);
            tabla.setRowSelectionInterval(filaVista, filaVista);
            tabla.scrollRectToVisible(tabla.getCellRect(filaVista, 0, true));
        } else {
            limpiarFormulario();
        }
    }

    // ========================================================= UTILIDADES

    private static JSpinner crearSpinnerFecha() {
        JSpinner s = new JSpinner(new SpinnerDateModel());
        s.setEditor(new JSpinner.DateEditor(s, "dd/MM/yyyy"));
        return s;
    }

    private static JSpinner crearSpinnerHora() {
        JSpinner s = new JSpinner(new SpinnerDateModel());
        s.setEditor(new JSpinner.DateEditor(s, "HH:mm"));
        return s;
    }

    private static Date aDate(LocalDate fecha) {
        return Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private static LocalDate aLocalDate(Date fecha) {
        return fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private int fila(JPanel panel, GridBagConstraints c, int fila, String etiqueta, JComponent campo) {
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

    private static TitledBorder borde(String titulo) {
        TitledBorder b = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(COLOR_PRINCIPAL), titulo);
        b.setTitleColor(COLOR_PRINCIPAL);
        b.setTitleFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        return b;
    }

    private static JButton boton(String texto, Color color, String ayuda) {
        JButton b = new JButton(texto);
        b.setForeground(color);
        b.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        b.setToolTipText(ayuda);
        b.setFocusPainted(false);
        return b;
    }

    private void estado(String mensaje) {
        lblEstado.setText(mensaje);
    }

    private void aviso(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private void errorBD(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Error en la base de datos:\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    // Acceso para pruebas
    public JTable getTabla() {
        return tabla;
    }

    /** Pinta la columna "Estado" con colores (Hoy, Próximo, Pasado). */
    private static class RenderEstado extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel,
                                                       boolean foco, int fila, int col) {
            Component c = super.getTableCellRendererComponent(t, valor, sel, foco, fila, col);
            setHorizontalAlignment(CENTER);
            setFont(getFont().deriveFont(Font.BOLD));
            if (!sel) {
                if ("Hoy".equals(valor)) {
                    c.setForeground(new Color(230, 81, 0));
                } else if ("Pasado".equals(valor)) {
                    c.setForeground(Color.GRAY);
                } else {
                    c.setForeground(VERDE);
                }
            }
            return c;
        }
    }
}
