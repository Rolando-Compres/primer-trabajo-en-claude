package agenda.modelo;

/** Tipos de evento que se pueden agendar. */
public enum Categoria {

    PERSONAL("Personal"),
    ESTUDIO("Estudio"),
    TRABAJO("Trabajo"),
    SALUD("Salud"),
    FAMILIA("Familia"),
    OTRO("Otro");

    private final String nombre;

    Categoria(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    /** Convierte el texto guardado en la base de datos a una categoría. */
    public static Categoria desdeTexto(String texto) {
        for (Categoria c : values()) {
            if (c.name().equalsIgnoreCase(texto) || c.nombre.equalsIgnoreCase(texto)) {
                return c;
            }
        }
        return OTRO;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
