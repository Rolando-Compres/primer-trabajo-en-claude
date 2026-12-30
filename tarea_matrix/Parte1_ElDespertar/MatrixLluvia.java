import java.util.Random;

/**
 * PARTE 1 - EL DESPERTAR
 * Efecto "lluvia de código" de la película Matrix, en la consola.
 *
 * Idea general (lo que entendí):
 *  - La pantalla se divide en columnas. En algunas columnas cae una "gota",
 *    que es una cadena vertical de caracteres aleatorios.
 *  - La cabeza de la gota (el carácter de más abajo) se pinta en blanco,
 *    el cuerpo en verde brillante y la cola en verde oscuro.
 *  - En cada "cuadro" (frame) todas las gotas bajan una posición, se dibuja
 *    la pantalla completa y se espera unos milisegundos. Así se ve la animación.
 *
 * Se usan códigos ANSI (secuencias que empiezan con \033[ ) para dar color,
 * mover el cursor y ocultarlo. Se recomienda ejecutarlo en una terminal
 * (Windows Terminal, PowerShell, la terminal de Linux/Mac o la de VS Code).
 *
 * Compilar:  javac MatrixLluvia.java
 * Ejecutar:  java MatrixLluvia          (Ctrl + C para salir)
 *            java MatrixLluvia 20       (se detiene sola a los 20 segundos)
 */
public class MatrixLluvia {

    public static void main(String[] args) throws InterruptedException {
        // Tamaño de la "pantalla" en caracteres (columnas x filas)
        int ancho = 80;
        int alto = 24;

        // Si se pasa un número como argumento, es la duración en segundos
        int segundos = args.length > 0 ? Integer.parseInt(args[0]) : 0;

        // Se crea el objeto Matrix y se pone a correr la animación
        Matrix matrix = new Matrix(ancho, alto);
        matrix.iniciar(segundos);
    }
}

/**
 * Clase Gota: representa UNA columna de caracteres que cae.
 * Cada gota tiene su propia posición, longitud y velocidad (encapsulamiento:
 * los atributos son privados y solo la propia gota los modifica).
 */
class Gota {

    // Caracteres que puede mostrar la lluvia (números, letras y símbolos)
    private static final String CARACTERES =
            "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ@#$%&*+=<>?";

    private final int columna;      // columna de la pantalla donde cae
    private final int altoPantalla; // para saber cuándo salió de la pantalla
    private final Random random;
    private double fila;            // fila de la cabeza (double para velocidades distintas)
    private int longitud;           // cuántos caracteres mide la gota
    private double velocidad;       // cuántas filas baja por cuadro
    private char[] cadena;          // los caracteres de la gota

    public Gota(int columna, int altoPantalla, Random random) {
        this.columna = columna;
        this.altoPantalla = altoPantalla;
        this.random = random;
        reiniciar();
        // Al principio cada gota arranca a una altura distinta (arriba de la pantalla)
        this.fila = -random.nextInt(altoPantalla * 2);
    }

    /** Vuelve a colocar la gota arriba con una longitud y velocidad nuevas. */
    private void reiniciar() {
        fila = -random.nextInt(10);
        longitud = 4 + random.nextInt(altoPantalla / 2);
        velocidad = 0.3 + random.nextDouble() * 0.9;
        cadena = new char[longitud];
        for (int i = 0; i < longitud; i++) {
            cadena[i] = caracterAleatorio();
        }
    }

    /** Elige un carácter al azar de la lista. */
    private char caracterAleatorio() {
        return CARACTERES.charAt(random.nextInt(CARACTERES.length()));
    }

    /** Mueve la gota hacia abajo. Si ya salió de la pantalla, empieza de nuevo. */
    public void avanzar() {
        fila += velocidad;
        // De vez en cuando un carácter cambia, como en la película
        if (random.nextInt(10) == 0) {
            cadena[random.nextInt(longitud)] = caracterAleatorio();
        }
        if (fila - longitud > altoPantalla) {
            reiniciar();
        }
    }

    /**
     * Dibuja la gota en la pantalla.
     * i = 0 es la cabeza; mientras mayor es i, más arriba (más vieja) es la parte.
     */
    public void dibujar(Pantalla pantalla) {
        int cabeza = (int) fila;
        for (int i = 0; i < longitud; i++) {
            int y = cabeza - i;
            if (y < 0 || y >= altoPantalla) {
                continue; // esta parte de la gota no está dentro de la pantalla
            }
            int color;
            if (i == 0) {
                color = Pantalla.BLANCO;          // cabeza
            } else if (i < longitud / 2) {
                color = Pantalla.VERDE_BRILLANTE; // cuerpo
            } else {
                color = Pantalla.VERDE_OSCURO;    // cola
            }
            pantalla.poner(columna, y, cadena[i], color);
        }
    }
}

/**
 * Clase Pantalla: guarda qué carácter y qué color hay en cada posición,
 * y se encarga de imprimir todo en la consola de una sola vez
 * (imprimir todo junto evita que la imagen parpadee).
 */
class Pantalla {

    // Códigos de color (se traducen a secuencias ANSI al imprimir)
    public static final int NADA = 0;
    public static final int VERDE_OSCURO = 1;
    public static final int VERDE_BRILLANTE = 2;
    public static final int BLANCO = 3;

    private static final String[] ANSI = {
        "",              // NADA
        "\033[32m",      // verde normal (oscuro)
        "\033[92m",      // verde brillante
        "\033[97;1m"     // blanco en negrita
    };
    private static final String RESET = "\033[0m";

    private final int ancho;
    private final int alto;
    private final char[][] caracteres;
    private final int[][] colores;

    public Pantalla(int ancho, int alto) {
        this.ancho = ancho;
        this.alto = alto;
        this.caracteres = new char[alto][ancho];
        this.colores = new int[alto][ancho];
    }

    /** Deja la pantalla en blanco (espacios sin color). */
    public void limpiar() {
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                caracteres[y][x] = ' ';
                colores[y][x] = NADA;
            }
        }
    }

    /** Coloca un carácter con su color en la posición (x, y). */
    public void poner(int x, int y, char c, int color) {
        caracteres[y][x] = c;
        colores[y][x] = color;
    }

    /** Construye el cuadro completo en un StringBuilder y lo imprime. */
    public void mostrar() {
        StringBuilder sb = new StringBuilder();
        sb.append("\033[H"); // mueve el cursor a la esquina superior izquierda
        for (int y = 0; y < alto; y++) {
            int colorActual = -1;
            for (int x = 0; x < ancho; x++) {
                int color = colores[y][x];
                if (color != colorActual) { // solo cambia el color cuando hace falta
                    sb.append(RESET).append(ANSI[color]);
                    colorActual = color;
                }
                sb.append(caracteres[y][x]);
            }
            sb.append(RESET).append('\n');
        }
        System.out.print(sb);
        System.out.flush();
    }
}

/**
 * Clase Matrix: une todo. Tiene una Pantalla y un arreglo de Gotas
 * (una cada dos columnas) y contiene el ciclo principal de la animación.
 */
class Matrix {

    private static final int MILISEGUNDOS_POR_CUADRO = 60;

    private final Pantalla pantalla;
    private final Gota[] gotas;

    public Matrix(int ancho, int alto) {
        Random random = new Random();
        pantalla = new Pantalla(ancho, alto);
        // Una gota cada dos columnas: así queda un espacio entre columnas,
        // como en la película.
        gotas = new Gota[ancho / 2];
        for (int i = 0; i < gotas.length; i++) {
            gotas[i] = new Gota(i * 2, alto, random); // un objeto Gota por columna
        }
    }

    /** Corre la animación. Si segundos es 0, corre hasta que se presione Ctrl + C. */
    public void iniciar(int segundos) throws InterruptedException {
        // Al cerrar el programa se vuelve a mostrar el cursor y se quitan los colores
        Runtime.getRuntime().addShutdownHook(new Thread(() ->
                System.out.print("\033[0m\033[?25h\n")));

        System.out.print("\033[2J\033[?25l"); // borra la consola y oculta el cursor
        long fin = System.currentTimeMillis() + segundos * 1000L;

        while (segundos == 0 || System.currentTimeMillis() < fin) {
            pantalla.limpiar();
            for (Gota gota : gotas) {
                gota.avanzar();
                gota.dibujar(pantalla);
            }
            pantalla.mostrar();
            Thread.sleep(MILISEGUNDOS_POR_CUADRO); // pausa entre cuadros
        }
    }
}
