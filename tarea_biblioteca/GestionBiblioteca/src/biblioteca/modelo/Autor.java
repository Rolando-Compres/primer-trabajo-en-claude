package biblioteca.modelo;

/**
 * Representa a un autor de libros.
 * Hereda de {@link Persona} (herencia) e implementa {@link Describible} (interfaz).
 */
public class Autor extends Persona implements Describible {

    private static final long serialVersionUID = 1L;

    private String nacionalidad;
    private int anioNacimiento;
    private String biografia;

    public Autor() {
        super();
    }

    public Autor(String nombre, String apellido, String nacionalidad,
                 int anioNacimiento, String biografia) {
        super(nombre, apellido);
        this.nacionalidad = nacionalidad;
        this.anioNacimiento = anioNacimiento;
        this.biografia = biografia;
    }

    public String getNacionalidad() {
        return nacionalidad;
    }

    public void setNacionalidad(String nacionalidad) {
        this.nacionalidad = nacionalidad;
    }

    public int getAnioNacimiento() {
        return anioNacimiento;
    }

    public void setAnioNacimiento(int anioNacimiento) {
        this.anioNacimiento = anioNacimiento;
    }

    public String getBiografia() {
        return biografia;
    }

    public void setBiografia(String biografia) {
        this.biografia = biografia;
    }

    /** Copia los datos editables de otro autor (se usa al editar). */
    public void copiarDatosDe(Autor otro) {
        setNombre(otro.getNombre());
        setApellido(otro.getApellido());
        this.nacionalidad = otro.nacionalidad;
        this.anioNacimiento = otro.anioNacimiento;
        this.biografia = otro.biografia;
    }

    @Override
    public String getResumen() {
        return "Autor: " + getNombreCompleto() + " (" + nacionalidad + ", " + anioNacimiento + ")";
    }
}
