package biblioteca.servicio;

import java.util.ArrayList;
import java.util.List;

import biblioteca.modelo.Libro;

/**
 * Combina varios filtros: un libro se acepta solo si cumple TODOS.
 * Permite, por ejemplo, buscar "novelas de García Márquez que contengan 'amor'".
 */
public class FiltroCompuesto implements FiltroLibro {

    private final List<FiltroLibro> filtros = new ArrayList<>();

    public FiltroCompuesto agregar(FiltroLibro filtro) {
        filtros.add(filtro);
        return this;
    }

    public boolean estaVacio() {
        return filtros.isEmpty();
    }

    @Override
    public boolean cumple(Libro libro) {
        for (FiltroLibro f : filtros) {
            if (!f.cumple(libro)) {
                return false;
            }
        }
        return true;
    }
}
