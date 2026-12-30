package biblioteca.vista;

/**
 * Interfaz que usan los paneles para avisar a la ventana principal
 * que los datos cambiaron o que debe mostrarse un mensaje en la barra de estado.
 * La implementa {@link VentanaPrincipal}.
 */
public interface OyenteCambios {

    /** Se llama cuando se crean, editan o eliminan datos. */
    void datosCambiados();

    /** Muestra un mensaje en la barra de estado. */
    void mostrarEstado(String mensaje);
}
