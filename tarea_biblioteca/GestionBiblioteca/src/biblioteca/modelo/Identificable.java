package biblioteca.modelo;

/**
 * Interfaz que deben implementar todas las entidades que se guardan
 * en un repositorio. Garantiza que cada objeto tenga un identificador único.
 */
public interface Identificable {

    int getId();

    void setId(int id);
}
