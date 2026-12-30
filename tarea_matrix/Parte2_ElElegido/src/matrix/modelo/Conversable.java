package matrix.modelo;

/**
 * Interfaz para los personajes con los que se puede hablar (no pelean).
 * La implementa el Oráculo. Si en el futuro se agrega a Morfeo o a Trinity,
 * solo tienen que implementar esta interfaz.
 */
public interface Conversable {

    String getNombre();

    /** Lo que dice el personaje al Elegido. */
    String hablar(Elegido elegido);
}
