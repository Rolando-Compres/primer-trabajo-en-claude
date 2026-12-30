package agenda.vista;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import agenda.modelo.Evento;

/** Modelo de la JTable que muestra los eventos de la agenda. */
public class ModeloTablaEventos extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private static final String[] COLUMNAS = {"ID", "Fecha", "Hora", "Título", "Lugar", "Categoría", "Estado"};

    private List<Evento> eventos = new ArrayList<>();

    public void setEventos(List<Evento> eventos) {
        this.eventos = new ArrayList<>(eventos);
        fireTableDataChanged();
    }

    public Evento getEvento(int fila) {
        return eventos.get(fila);
    }

    /** Devuelve la fila donde está el evento con ese id, o -1. */
    public int buscarFila(int id) {
        for (int i = 0; i < eventos.size(); i++) {
            if (eventos.get(i).getId() == id) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int getRowCount() {
        return eventos.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNAS.length;
    }

    @Override
    public String getColumnName(int columna) {
        return COLUMNAS[columna];
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Evento e = eventos.get(fila);
        switch (columna) {
            case 0: return e.getId();
            case 1: return e.getFechaTexto();
            case 2: return e.getHoraTexto();
            case 3: return e.getTitulo();
            case 4: return e.getLugar();
            case 5: return e.getCategoria().getNombre();
            case 6: return estado(e);
            default: return null;
        }
    }

    /** Indica si el evento ya pasó, es hoy o es próximo. */
    public static String estado(Evento e) {
        LocalDate hoy = LocalDate.now();
        if (e.getFecha().isBefore(hoy)) {
            return "Pasado";
        }
        if (e.getFecha().isEqual(hoy)) {
            return "Hoy";
        }
        return "Próximo";
    }

    @Override
    public Class<?> getColumnClass(int columna) {
        return columna == 0 ? Integer.class : String.class;
    }

    @Override
    public boolean isCellEditable(int fila, int columna) {
        return false;
    }
}
