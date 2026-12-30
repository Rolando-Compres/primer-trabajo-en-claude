package biblioteca.persistencia;

import java.io.Serializable;

/**
 * Agrupa los dos repositorios para poder guardarlos y cargarlos
 * juntos en un solo archivo (serialización de objetos).
 */
public class DatosBiblioteca implements Serializable {

    private static final long serialVersionUID = 1L;

    private final RepositorioAutores autores;
    private final RepositorioLibros libros;

    public DatosBiblioteca() {
        this(new RepositorioAutores(), new RepositorioLibros());
    }

    public DatosBiblioteca(RepositorioAutores autores, RepositorioLibros libros) {
        this.autores = autores;
        this.libros = libros;
    }

    public RepositorioAutores getAutores() {
        return autores;
    }

    public RepositorioLibros getLibros() {
        return libros;
    }
}
