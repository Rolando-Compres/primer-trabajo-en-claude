package matrix.consola;

import java.util.Scanner;

/**
 * Lee lo que escribe el usuario y valida que sea una opción correcta.
 * Centralizar la lectura evita repetir el manejo de errores en cada menú.
 */
public class Lector {

    private final Scanner scanner = new Scanner(System.in);
    /** Si es true, se repite en pantalla lo leído (útil cuando la entrada viene de un archivo). */
    private final boolean eco;

    public Lector(boolean eco) {
        this.eco = eco;
    }

    /** Pide un número entre min y max; insiste hasta que sea válido. */
    public int opcion(String mensaje, int min, int max) {
        while (true) {
            System.out.print(Consola.color(Consola.CIAN, mensaje + " ") + Consola.color(Consola.VERDE, "> "));
            String texto = leerLinea();
            try {
                int n = Integer.parseInt(texto.trim());
                if (n >= min && n <= max) {
                    return n;
                }
            } catch (NumberFormatException e) {
                // se muestra el mensaje de abajo
            }
            Consola.linea(Consola.ROJO, "  Opción no válida. Escriba un número del " + min + " al " + max + ".");
        }
    }

    /** Pide un texto; si se deja vacío devuelve el valor por defecto. */
    public String texto(String mensaje, String porDefecto) {
        System.out.print(Consola.color(Consola.CIAN, mensaje + " ") + Consola.color(Consola.VERDE, "> "));
        String texto = leerLinea().trim();
        return texto.isEmpty() ? porDefecto : texto;
    }

    /** Espera a que el usuario presione Enter. */
    public void pausa() {
        System.out.print(Consola.color(Consola.GRIS, "  [Presione Enter para continuar]"));
        leerLinea();
    }

    private String leerLinea() {
        if (!scanner.hasNextLine()) {
            Consola.vacia();
            Consola.linea(Consola.VERDE, "Conexión con la Matrix terminada.");
            System.exit(0);
        }
        String linea = scanner.nextLine();
        if (eco) {
            System.out.println(linea);
        }
        return linea;
    }
}
