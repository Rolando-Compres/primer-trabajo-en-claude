package agenda.datos;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import agenda.modelo.Categoria;
import agenda.modelo.Evento;

/**
 * Interfaz DAO (Data Access Object): define las operaciones que se
 * pueden hacer con los eventos en la base de datos.
 */
public interface EventoDAO {

    /** INSERT: guarda un evento nuevo y le asigna su id. */
    void guardar(Evento evento) throws SQLException;

    /** UPDATE: modifica un evento existente. Devuelve true si se actualizó. */
    boolean actualizar(Evento evento) throws SQLException;

    /** DELETE: borra el evento con ese id. Devuelve true si se borró. */
    boolean borrar(int id) throws SQLException;

    /** SELECT: devuelve todos los eventos ordenados por fecha y hora. */
    List<Evento> listarTodos() throws SQLException;

    /**
     * SELECT con filtros. Los parámetros nulos o vacíos se ignoran.
     *
     * @param texto     busca en título, lugar y descripción
     * @param desde     fecha mínima (incluida)
     * @param hasta     fecha máxima (incluida)
     * @param categoria categoría exacta
     */
    List<Evento> buscar(String texto, LocalDate desde, LocalDate hasta, Categoria categoria) throws SQLException;

    /** Cantidad total de eventos guardados. */
    int contar() throws SQLException;
}
