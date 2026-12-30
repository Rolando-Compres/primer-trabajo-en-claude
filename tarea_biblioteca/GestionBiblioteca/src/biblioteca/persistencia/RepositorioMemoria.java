package biblioteca.persistencia;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import biblioteca.modelo.Identificable;

/**
 * Implementación abstracta y genérica de {@link Repositorio} que guarda
 * los datos en memoria usando un {@link ArrayList}. Las subclases
 * ({@link RepositorioAutores} y {@link RepositorioLibros}) heredan todo
 * el CRUD y solo agregan búsquedas específicas.
 *
 * @param <T> tipo de entidad
 */
public abstract class RepositorioMemoria<T extends Identificable>
        implements Repositorio<T>, Serializable {

    private static final long serialVersionUID = 1L;

    protected final List<T> elementos = new ArrayList<>();
    private int siguienteId = 1;

    @Override
    public T agregar(T entidad) {
        entidad.setId(siguienteId++);
        elementos.add(entidad);
        return entidad;
    }

    @Override
    public boolean actualizar(T entidad) {
        for (int i = 0; i < elementos.size(); i++) {
            if (elementos.get(i).getId() == entidad.getId()) {
                elementos.set(i, entidad);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean eliminar(int id) {
        return elementos.removeIf(e -> e.getId() == id);
    }

    @Override
    public Optional<T> buscarPorId(int id) {
        return elementos.stream().filter(e -> e.getId() == id).findFirst();
    }

    @Override
    public List<T> listarTodos() {
        return new ArrayList<>(elementos);
    }

    @Override
    public int cantidad() {
        return elementos.size();
    }

    @Override
    public void limpiar() {
        elementos.clear();
        siguienteId = 1;
    }
}
