package biblioteca.servicio;

import biblioteca.modelo.Libro;

/** Acepta los libros cuyo título contenga el texto buscado (sin importar mayúsculas). */
public class FiltroPorTitulo implements FiltroLibro {

    private final String texto;

    public FiltroPorTitulo(String texto) {
        this.texto = texto == null ? "" : texto.trim().toLowerCase();
    }

    @Override
    public boolean cumple(Libro libro) {
        return libro.getTitulo() != null && libro.getTitulo().toLowerCase().contains(texto);
    }
}
