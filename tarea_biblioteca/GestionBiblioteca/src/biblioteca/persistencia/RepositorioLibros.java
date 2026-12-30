package biblioteca.persistencia;

import java.util.List;
import java.util.stream.Collectors;

import biblioteca.modelo.Autor;
import biblioteca.modelo.Libro;

/**
 * Repositorio de libros. Hereda el CRUD de {@link RepositorioMemoria}.
 */
public class RepositorioLibros extends RepositorioMemoria<Libro> {

    private static final long serialVersionUID = 1L;

    /** Devuelve los libros escritos por el autor indicado. */
    public List<Libro> buscarPorAutor(Autor autor) {
        return elementos.stream()
                .filter(l -> l.getAutor() != null && l.getAutor().getId() == autor.getId())
                .collect(Collectors.toList());
    }

    /** Indica si ya existe otro libro con el mismo ISBN. */
    public boolean existeIsbn(String isbn, int idExcluido) {
        return elementos.stream()
                .anyMatch(l -> l.getId() != idExcluido
                        && l.getIsbn() != null
                        && l.getIsbn().equalsIgnoreCase(isbn));
    }
}
