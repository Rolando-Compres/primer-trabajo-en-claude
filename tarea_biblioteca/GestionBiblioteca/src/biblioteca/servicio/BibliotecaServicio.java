package biblioteca.servicio;

import java.io.File;
import java.io.IOException;
import java.time.Year;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import biblioteca.modelo.Autor;
import biblioteca.modelo.Genero;
import biblioteca.modelo.Libro;
import biblioteca.persistencia.DatosBiblioteca;
import biblioteca.persistencia.GestorArchivos;
import biblioteca.persistencia.RepositorioAutores;
import biblioteca.persistencia.RepositorioLibros;

/**
 * Capa de lógica de negocio. La interfaz gráfica nunca toca los
 * repositorios directamente: siempre pasa por este servicio, que
 * valida los datos antes de guardarlos.
 */
public class BibliotecaServicio {

    private DatosBiblioteca datos = new DatosBiblioteca();
    private final GestorArchivos gestorArchivos = new GestorArchivos();
    private File archivoActual;
    private boolean modificado;

    // ------------------------------------------------------------------ Autores

    public Autor guardarAutor(Autor autor) throws ValidacionException {
        validarAutor(autor);
        RepositorioAutores repo = datos.getAutores();
        Autor resultado = autor;
        if (autor.getId() == 0) {
            repo.agregar(autor);
        } else {
            // Se actualiza el objeto existente para que los libros que lo
            // referencian vean los cambios.
            Autor existente = repo.buscarPorId(autor.getId())
                    .orElseThrow(() -> new ValidacionException("El autor ya no existe."));
            existente.copiarDatosDe(autor);
            repo.actualizar(existente);
            resultado = existente;
        }
        modificado = true;
        return resultado;
    }

    /** Elimina un autor y, si tiene libros, también los elimina. */
    public void eliminarAutor(Autor autor) {
        for (Libro l : datos.getLibros().buscarPorAutor(autor)) {
            datos.getLibros().eliminar(l.getId());
        }
        datos.getAutores().eliminar(autor.getId());
        modificado = true;
    }

    public List<Autor> listarAutores() {
        return datos.getAutores().listarTodos().stream()
                .sorted(Comparator.comparing(Autor::getApellido, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    public List<Autor> buscarAutores(String texto) {
        return datos.getAutores().buscarPorTexto(texto);
    }

    public int contarLibrosDe(Autor autor) {
        return datos.getLibros().buscarPorAutor(autor).size();
    }

    // ------------------------------------------------------------------- Libros

    public Libro guardarLibro(Libro libro) throws ValidacionException {
        validarLibro(libro);
        RepositorioLibros repo = datos.getLibros();
        Libro resultado = libro;
        if (libro.getId() == 0) {
            repo.agregar(libro);
        } else {
            Libro existente = repo.buscarPorId(libro.getId())
                    .orElseThrow(() -> new ValidacionException("El libro ya no existe."));
            existente.copiarDatosDe(libro);
            repo.actualizar(existente);
            resultado = existente;
        }
        modificado = true;
        return resultado;
    }

    public void eliminarLibro(Libro libro) {
        datos.getLibros().eliminar(libro.getId());
        modificado = true;
    }

    public List<Libro> listarLibros() {
        return datos.getLibros().listarTodos();
    }

    /** Devuelve los libros que cumplen el filtro (polimorfismo con {@link FiltroLibro}). */
    public List<Libro> buscarLibros(FiltroLibro filtro) {
        return datos.getLibros().listarTodos().stream()
                .filter(filtro::cumple)
                .collect(Collectors.toList());
    }

    /** Arma un filtro compuesto a partir de los criterios de la pantalla. */
    public FiltroLibro crearFiltro(String titulo, String autor, Genero genero) {
        FiltroCompuesto filtro = new FiltroCompuesto();
        if (titulo != null && !titulo.isBlank()) {
            filtro.agregar(new FiltroPorTitulo(titulo));
        }
        if (autor != null && !autor.isBlank()) {
            filtro.agregar(new FiltroPorAutor(autor));
        }
        if (genero != null) {
            filtro.agregar(new FiltroPorGenero(genero));
        }
        return filtro.estaVacio() ? FiltroLibro.todos() : filtro;
    }

    // -------------------------------------------------------------- Validaciones

    private void validarAutor(Autor a) throws ValidacionException {
        if (vacio(a.getNombre())) {
            throw new ValidacionException("El nombre del autor es obligatorio.");
        }
        if (vacio(a.getApellido())) {
            throw new ValidacionException("El apellido del autor es obligatorio.");
        }
        int anioActual = Year.now().getValue();
        if (a.getAnioNacimiento() < 0 || a.getAnioNacimiento() > anioActual) {
            throw new ValidacionException("El año de nacimiento debe estar entre 0 y " + anioActual + ".");
        }
    }

    private void validarLibro(Libro l) throws ValidacionException {
        if (vacio(l.getTitulo())) {
            throw new ValidacionException("El título del libro es obligatorio.");
        }
        if (l.getAutor() == null) {
            throw new ValidacionException("Debe seleccionar un autor. Si no existe, créelo en la pestaña Autores.");
        }
        if (l.getGenero() == null) {
            throw new ValidacionException("Debe seleccionar un género.");
        }
        int anioActual = Year.now().getValue();
        if (l.getAnioPublicacion() < 0 || l.getAnioPublicacion() > anioActual) {
            throw new ValidacionException("El año de publicación debe estar entre 0 y " + anioActual + ".");
        }
        if (l.getPaginas() <= 0) {
            throw new ValidacionException("La cantidad de páginas debe ser mayor que cero.");
        }
        if (!vacio(l.getIsbn()) && datos.getLibros().existeIsbn(l.getIsbn(), l.getId())) {
            throw new ValidacionException("Ya existe otro libro con el ISBN " + l.getIsbn() + ".");
        }
    }

    private boolean vacio(String s) {
        return s == null || s.isBlank();
    }

    // ------------------------------------------------------------------ Archivos

    public void nuevo() {
        datos = new DatosBiblioteca();
        archivoActual = null;
        modificado = false;
    }

    public void guardar(File archivo) throws IOException {
        gestorArchivos.guardar(datos, archivo);
        archivoActual = archivo;
        modificado = false;
    }

    public void cargar(File archivo) throws IOException {
        datos = gestorArchivos.cargar(archivo);
        archivoActual = archivo;
        modificado = false;
    }

    public void exportarLibros(File archivo) throws IOException {
        gestorArchivos.exportarLibrosCsv(listarLibros(), archivo);
    }

    public void exportarAutores(File archivo) throws IOException {
        gestorArchivos.exportarAutoresCsv(listarAutores(), archivo);
    }

    public File getArchivoActual() {
        return archivoActual;
    }

    public boolean isModificado() {
        return modificado;
    }

    // ------------------------------------------------------------ Datos de ejemplo

    /** Carga algunos autores y libros para probar la aplicación rápidamente. */
    public void cargarDatosDeEjemplo() {
        nuevo();
        RepositorioAutores ra = datos.getAutores();
        RepositorioLibros rl = datos.getLibros();

        Autor garcia = ra.agregar(new Autor("Gabriel", "García Márquez", "Colombiana", 1927,
                "Premio Nobel de Literatura 1982, máximo exponente del realismo mágico."));
        Autor allende = ra.agregar(new Autor("Isabel", "Allende", "Chilena", 1942,
                "Escritora chilena, una de las autoras en español más leídas del mundo."));
        Autor borges = ra.agregar(new Autor("Jorge Luis", "Borges", "Argentina", 1899,
                "Cuentista, poeta y ensayista argentino, figura clave de la literatura del siglo XX."));
        Autor christie = ra.agregar(new Autor("Agatha", "Christie", "Británica", 1890,
                "Conocida como la reina del crimen; creadora de Hércules Poirot."));
        Autor asimov = ra.agregar(new Autor("Isaac", "Asimov", "Estadounidense", 1920,
                "Bioquímico y escritor, autor de las Tres Leyes de la Robótica."));
        Autor tolkien = ra.agregar(new Autor("J. R. R.", "Tolkien", "Británica", 1892,
                "Filólogo y escritor, creador de la Tierra Media."));

        rl.agregar(new Libro("Cien años de soledad", "978-0307474728", 1967, 471, Genero.NOVELA, garcia,
                "La historia de la familia Buendía a lo largo de siete generaciones en Macondo."));
        rl.agregar(new Libro("El amor en los tiempos del cólera", "978-0307387264", 1985, 368, Genero.NOVELA, garcia,
                "Florentino Ariza espera más de cincuenta años para volver a declarar su amor a Fermina Daza."));
        rl.agregar(new Libro("La casa de los espíritus", "978-1501117015", 1982, 448, Genero.NOVELA, allende,
                "Saga de la familia Trueba con elementos de realismo mágico y contexto político."));
        rl.agregar(new Libro("Ficciones", "978-0802130303", 1944, 174, Genero.FANTASIA, borges,
                "Colección de cuentos con laberintos, espejos, bibliotecas infinitas y paradojas."));
        rl.agregar(new Libro("Asesinato en el Orient Express", "978-0062693662", 1934, 256, Genero.MISTERIO, christie,
                "Hércules Poirot investiga un asesinato a bordo de un tren detenido por la nieve."));
        rl.agregar(new Libro("Diez negritos", "978-8467045390", 1939, 272, Genero.MISTERIO, christie,
                "Diez desconocidos son invitados a una isla donde van muriendo uno a uno."));
        rl.agregar(new Libro("Fundación", "978-0553293357", 1951, 255, Genero.CIENCIA_FICCION, asimov,
                "Hari Seldon prevé la caída del Imperio Galáctico y crea la Fundación."));
        rl.agregar(new Libro("Yo, robot", "978-0553382563", 1950, 253, Genero.CIENCIA_FICCION, asimov,
                "Relatos sobre robots y las Tres Leyes de la Robótica."));
        rl.agregar(new Libro("El hobbit", "978-0547928227", 1937, 310, Genero.FANTASIA, tolkien,
                "Bilbo Bolsón emprende una aventura junto a trece enanos y el mago Gandalf."));
        rl.agregar(new Libro("El Aleph", "978-0142437889", 1949, 210, Genero.FANTASIA, borges,
                "Cuentos sobre la eternidad, la identidad y un punto que contiene todos los puntos."));
        modificado = false;
    }
}
