package biblioteca.vista;

import biblioteca.modelo.Libro;

/** Modelo de la tabla de libros. */
public class ModeloTablaLibros extends ModeloTablaBase<Libro> {

    private static final long serialVersionUID = 1L;

    public ModeloTablaLibros() {
        super("ID", "Título", "Autor", "Género", "Año", "Páginas", "ISBN");
    }

    @Override
    public int[] getAnchosColumnas() {
        return new int[] {35, 220, 150, 105, 50, 60, 120};
    }

    @Override
    protected Object obtenerValor(Libro l, int columna) {
        switch (columna) {
            case 0: return l.getId();
            case 1: return l.getTitulo();
            case 2: return l.getAutor() == null ? "" : l.getAutor().getNombreCompleto();
            case 3: return l.getGenero() == null ? "" : l.getGenero().getNombreVisible();
            case 4: return l.getAnioPublicacion();
            case 5: return l.getPaginas();
            case 6: return l.getIsbn();
            default: return null;
        }
    }
}
