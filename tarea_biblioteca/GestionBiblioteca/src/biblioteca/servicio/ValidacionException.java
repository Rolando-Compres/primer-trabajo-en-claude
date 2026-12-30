package biblioteca.servicio;

/**
 * Excepción propia que se lanza cuando los datos ingresados
 * por el usuario no son válidos. Hereda de {@link Exception}.
 */
public class ValidacionException extends Exception {

    private static final long serialVersionUID = 1L;

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
