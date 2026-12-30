package biblioteca.modelo;

/**
 * Interfaz para los objetos que pueden mostrar un resumen de sí mismos.
 * Se usa, por ejemplo, para los mensajes de confirmación y la barra de estado.
 */
public interface Describible {

    /** Devuelve un texto corto que describe al objeto. */
    String getResumen();
}
