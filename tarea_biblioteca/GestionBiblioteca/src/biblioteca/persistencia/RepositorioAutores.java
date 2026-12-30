package biblioteca.persistencia;

import java.util.List;
import java.util.stream.Collectors;

import biblioteca.modelo.Autor;

/**
 * Repositorio de autores. Hereda el CRUD de {@link RepositorioMemoria}.
 */
public class RepositorioAutores extends RepositorioMemoria<Autor> {

    private static final long serialVersionUID = 1L;

    /** Busca autores cuyo nombre completo o nacionalidad contenga el texto. */
    public List<Autor> buscarPorTexto(String texto) {
        String t = texto == null ? "" : texto.trim().toLowerCase();
        return elementos.stream()
                .filter(a -> a.getNombreCompleto().toLowerCase().contains(t)
                        || (a.getNacionalidad() != null
                            && a.getNacionalidad().toLowerCase().contains(t)))
                .collect(Collectors.toList());
    }
}
