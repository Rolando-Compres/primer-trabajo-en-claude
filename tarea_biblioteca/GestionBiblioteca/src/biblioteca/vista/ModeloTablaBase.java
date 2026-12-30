package biblioteca.vista;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

/**
 * Modelo de tabla genérico y abstracto. Las subclases solo indican
 * qué valor va en cada columna. Hereda de {@link AbstractTableModel}.
 *
 * @param <T> tipo de objeto que se muestra en cada fila
 */
public abstract class ModeloTablaBase<T> extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private final String[] columnas;
    private List<T> filas = new ArrayList<>();

    protected ModeloTablaBase(String... columnas) {
        this.columnas = columnas;
    }

    /** Valor que se muestra en la columna indicada para el objeto dado. */
    protected abstract Object obtenerValor(T objeto, int columna);

    /** Ancho preferido de cada columna (las subclases pueden redefinirlo). */
    public int[] getAnchosColumnas() {
        return null;
    }

    public void setDatos(List<T> datos) {
        this.filas = new ArrayList<>(datos);
        fireTableDataChanged();
    }

    public T getObjeto(int fila) {
        return filas.get(fila);
    }

    public int indiceDe(T objeto) {
        return filas.indexOf(objeto);
    }

    @Override
    public int getRowCount() {
        return filas.size();
    }

    @Override
    public int getColumnCount() {
        return columnas.length;
    }

    @Override
    public String getColumnName(int columna) {
        return columnas[columna];
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        return obtenerValor(filas.get(fila), columna);
    }

    @Override
    public Class<?> getColumnClass(int columna) {
        if (filas.isEmpty()) {
            return Object.class;
        }
        Object valor = getValueAt(0, columna);
        return valor == null ? Object.class : valor.getClass();
    }

    @Override
    public boolean isCellEditable(int fila, int columna) {
        return false;
    }
}
