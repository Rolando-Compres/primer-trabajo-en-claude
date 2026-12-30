package biblioteca.servicio;

import biblioteca.modelo.Libro;

/** Acepta los libros cuyo autor contenga el texto buscado en su nombre completo. */
public class FiltroPorAutor implements FiltroLibro {

    private final String texto;

    public FiltroPorAutor(String texto) {
        this.texto = texto == null ? "" : texto.trim().toLowerCase();
    }

    @Override
    public boolean cumple(Libro libro) {
        return libro.getAutor() != null
                && libro.getAutor().getNombreCompleto().toLowerCase().contains(texto);
    }
}
