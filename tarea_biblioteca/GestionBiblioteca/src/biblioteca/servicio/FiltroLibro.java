package biblioteca.servicio;

import biblioteca.modelo.Libro;

/**
 * Interfaz funcional que representa un criterio de búsqueda de libros.
 * Cada implementación (por título, por autor, por género...) decide
 * si un libro cumple o no el criterio. Esto es polimorfismo puro:
 * el servicio solo conoce la interfaz, no la clase concreta.
 */
@FunctionalInterface
public interface FiltroLibro {

    boolean cumple(Libro libro);

    /** Filtro que acepta todos los libros. */
    static FiltroLibro todos() {
        return libro -> true;
    }
}
