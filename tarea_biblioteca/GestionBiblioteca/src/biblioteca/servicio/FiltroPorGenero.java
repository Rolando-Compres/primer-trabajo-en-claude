package biblioteca.servicio;

import biblioteca.modelo.Genero;
import biblioteca.modelo.Libro;

/** Acepta solo los libros del género indicado. */
public class FiltroPorGenero implements FiltroLibro {

    private final Genero genero;

    public FiltroPorGenero(Genero genero) {
        this.genero = genero;
    }

    @Override
    public boolean cumple(Libro libro) {
        return libro.getGenero() == genero;
    }
}
