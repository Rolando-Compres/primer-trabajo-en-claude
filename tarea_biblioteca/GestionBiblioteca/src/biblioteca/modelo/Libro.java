package biblioteca.modelo;

/**
 * Representa un libro de la biblioteca.
 * Hereda de {@link EntidadBase} e implementa {@link Describible}.
 * Cada libro tiene un {@link Autor} asociado (relación de asociación).
 */
public class Libro extends EntidadBase implements Describible {

    private static final long serialVersionUID = 1L;

    private String titulo;
    private String isbn;
    private int anioPublicacion;
    private int paginas;
    private Genero genero;
    private Autor autor;
    private String descripcion;

    public Libro() {
        super();
    }

    public Libro(String titulo, String isbn, int anioPublicacion, int paginas,
                 Genero genero, Autor autor, String descripcion) {
        super();
        this.titulo = titulo;
        this.isbn = isbn;
        this.anioPublicacion = anioPublicacion;
        this.paginas = paginas;
        this.genero = genero;
        this.autor = autor;
        this.descripcion = descripcion;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public int getAnioPublicacion() {
        return anioPublicacion;
    }

    public void setAnioPublicacion(int anioPublicacion) {
        this.anioPublicacion = anioPublicacion;
    }

    public int getPaginas() {
        return paginas;
    }

    public void setPaginas(int paginas) {
        this.paginas = paginas;
    }

    public Genero getGenero() {
        return genero;
    }

    public void setGenero(Genero genero) {
        this.genero = genero;
    }

    public Autor getAutor() {
        return autor;
    }

    public void setAutor(Autor autor) {
        this.autor = autor;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /** Copia los datos editables de otro libro (se usa al editar). */
    public void copiarDatosDe(Libro otro) {
        this.titulo = otro.titulo;
        this.isbn = otro.isbn;
        this.anioPublicacion = otro.anioPublicacion;
        this.paginas = otro.paginas;
        this.genero = otro.genero;
        this.autor = otro.autor;
        this.descripcion = otro.descripcion;
    }

    @Override
    public String getResumen() {
        String nombreAutor = autor == null ? "sin autor" : autor.getNombreCompleto();
        return "Libro: \"" + titulo + "\" de " + nombreAutor + " (" + anioPublicacion + ")";
    }

    @Override
    public String toString() {
        return titulo;
    }
}
