package biblioteca.vista;

import java.util.function.ToIntFunction;

import biblioteca.modelo.Autor;

/** Modelo de la tabla de autores. */
public class ModeloTablaAutores extends ModeloTablaBase<Autor> {

    private static final long serialVersionUID = 1L;

    private final transient ToIntFunction<Autor> contadorLibros;

    public ModeloTablaAutores(ToIntFunction<Autor> contadorLibros) {
        super("ID", "Nombre", "Apellido", "Nacionalidad", "Año nac.", "N.º libros");
        this.contadorLibros = contadorLibros;
    }

    @Override
    public int[] getAnchosColumnas() {
        return new int[] {35, 130, 150, 120, 70, 70};
    }

    @Override
    protected Object obtenerValor(Autor a, int columna) {
        switch (columna) {
            case 0: return a.getId();
            case 1: return a.getNombre();
            case 2: return a.getApellido();
            case 3: return a.getNacionalidad();
            case 4: return a.getAnioNacimiento();
            case 5: return contadorLibros.applyAsInt(a);
            default: return null;
        }
    }
}
