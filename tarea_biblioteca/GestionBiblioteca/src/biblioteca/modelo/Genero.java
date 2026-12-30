package biblioteca.modelo;

/**
 * Géneros literarios disponibles. Cada valor se representa en la interfaz
 * con un radio button.
 */
public enum Genero {

    NOVELA("Novela"),
    CIENCIA_FICCION("Ciencia ficción"),
    FANTASIA("Fantasía"),
    MISTERIO("Misterio"),
    HISTORIA("Historia"),
    POESIA("Poesía"),
    INFANTIL("Infantil"),
    TECNOLOGIA("Tecnología");

    private final String nombreVisible;

    Genero(String nombreVisible) {
        this.nombreVisible = nombreVisible;
    }

    public String getNombreVisible() {
        return nombreVisible;
    }

    @Override
    public String toString() {
        return nombreVisible;
    }
}
