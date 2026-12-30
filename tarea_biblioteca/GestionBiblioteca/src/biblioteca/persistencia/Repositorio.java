package biblioteca.persistencia;

import java.util.List;
import java.util.Optional;

import biblioteca.modelo.Identificable;

/**
 * Interfaz genérica que define las operaciones CRUD
 * (Crear, Leer, Actualizar, Eliminar) de un repositorio.
 *
 * @param <T> tipo de entidad, debe implementar {@link Identificable}
 */
public interface Repositorio<T extends Identificable> {

    /** Agrega una entidad nueva y le asigna un id. */
    T agregar(T entidad);

    /** Reemplaza la entidad que tenga el mismo id. */
    boolean actualizar(T entidad);

    /** Elimina la entidad con el id indicado. */
    boolean eliminar(int id);

    /** Busca una entidad por su id. */
    Optional<T> buscarPorId(int id);

    /** Devuelve una copia de la lista de entidades. */
    List<T> listarTodos();

    /** Cantidad de entidades guardadas. */
    int cantidad();

    /** Elimina todas las entidades. */
    void limpiar();
}
