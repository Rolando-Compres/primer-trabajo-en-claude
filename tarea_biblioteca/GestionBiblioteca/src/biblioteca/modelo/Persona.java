package biblioteca.modelo;

/**
 * Clase abstracta que representa a una persona.
 * Hereda de {@link EntidadBase} y sirve como superclase de {@link Autor}.
 */
public abstract class Persona extends EntidadBase {

    private static final long serialVersionUID = 1L;

    private String nombre;
    private String apellido;

    protected Persona() {
        super();
    }

    protected Persona(String nombre, String apellido) {
        super();
        this.nombre = nombre;
        this.apellido = apellido;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    /** Devuelve "Nombre Apellido". */
    public String getNombreCompleto() {
        return (nombre + " " + apellido).trim();
    }

    @Override
    public String toString() {
        return getNombreCompleto();
    }
}
