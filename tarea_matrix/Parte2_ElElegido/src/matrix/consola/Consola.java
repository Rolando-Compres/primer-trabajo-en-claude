package matrix.consola;

/**
 * Utilidades para escribir en la consola con estilo "Matrix":
 * colores ANSI, efecto de máquina de escribir, barras de vida y marcos.
 *
 * DECISIÓN DE DISEÑO: todos los códigos ANSI están aquí y en ningún otro lugar.
 * Así, si una consola no soporta colores, basta con desactivarlos en esta clase
 * (argumento "sin-color") y el resto del programa no cambia.
 */
public final class Consola {

    // Colores ANSI
    public static final String RESET = "\033[0m";
    public static final String VERDE = "\033[92m";
    public static final String VERDE_OSCURO = "\033[32m";
    public static final String BLANCO = "\033[97;1m";
    public static final String ROJO = "\033[91m";
    public static final String AZUL = "\033[94m";
    public static final String AMARILLO = "\033[93m";
    public static final String CIAN = "\033[96m";
    public static final String MAGENTA = "\033[95m";
    public static final String GRIS = "\033[90m";

    private static boolean colores = true;
    private static int retardoEscritura = 12; // milisegundos por letra

    private Consola() {
    }

    public static void setColores(boolean activos) {
        colores = activos;
    }

    public static boolean hayColores() {
        return colores;
    }

    /** Cambia la velocidad del efecto máquina de escribir (0 = instantáneo). */
    public static void setRetardoEscritura(int ms) {
        retardoEscritura = ms;
    }

    /** Devuelve el texto con color (o sin color si están desactivados). */
    public static String color(String codigo, String texto) {
        return colores ? codigo + texto + RESET : texto;
    }

    public static void linea(String texto) {
        System.out.println(texto);
    }

    public static void linea(String codigo, String texto) {
        System.out.println(color(codigo, texto));
    }

    public static void vacia() {
        System.out.println();
    }

    /** Escribe letra por letra, como una terminal de la película. */
    public static void escribir(String codigo, String texto) {
        if (colores) {
            System.out.print(codigo);
        }
        for (char c : texto.toCharArray()) {
            System.out.print(c);
            System.out.flush();
            dormir(retardoEscritura);
        }
        if (colores) {
            System.out.print(RESET);
        }
        System.out.println();
    }

    /** Borra la consola (solo funciona si la consola acepta códigos ANSI). */
    public static void limpiar() {
        if (colores) {
            System.out.print("\033[H\033[2J");
            System.out.flush();
        } else {
            for (int i = 0; i < 3; i++) {
                System.out.println();
            }
        }
    }

    /** Barra del tipo [██████░░░░] 60/100 con color según el porcentaje. */
    public static String barra(int actual, int maximo, int largo, String colorLleno) {
        int llenos = maximo == 0 ? 0 : (int) Math.round((double) actual / maximo * largo);
        llenos = Math.max(0, Math.min(largo, llenos));
        String lleno = "█".repeat(llenos);
        String vacio = "░".repeat(largo - llenos);
        return "[" + color(colorLleno, lleno) + color(GRIS, vacio) + "] " + actual + "/" + maximo;
    }

    /** Dibuja un título dentro de un marco doble. */
    public static void marco(String codigo, String titulo) {
        int ancho = Math.max(titulo.length() + 4, 50);
        String borde = "═".repeat(ancho);
        int izquierda = (ancho - titulo.length()) / 2;
        int derecha = ancho - titulo.length() - izquierda;
        linea(codigo, "╔" + borde + "╗");
        linea(codigo, "║" + " ".repeat(izquierda) + titulo + " ".repeat(derecha) + "║");
        linea(codigo, "╚" + borde + "╝");
    }

    public static void separador() {
        linea(VERDE_OSCURO, "─".repeat(60));
    }

    public static void dormir(int ms) {
        if (ms <= 0) {
            return;
        }
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
