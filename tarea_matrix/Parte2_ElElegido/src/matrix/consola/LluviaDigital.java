package matrix.consola;

import java.util.Random;

/**
 * Lluvia de código (versión mejorada de la Parte 1).
 * Cambios respecto a la Parte 1:
 *  - Se puede elegir el color (verde, rojo cuando hay agentes, azul para el dojo).
 *  - Se puede escribir un mensaje en el centro de la pantalla mientras llueve.
 *  - Usa más ceros y unos (código binario) además de letras y símbolos.
 */
public class LluviaDigital {

    // Solo caracteres de ancho simple, para que las columnas no se descuadren
    private static final String CARACTERES = "0101ABCDEFGHIJKLMNOPQRSTUVWXYZ$#@%&*+=<>";

    private final int ancho;
    private final int alto;
    private final Random random = new Random();
    private final double[] filas;
    private final double[] velocidades;
    private final int[] largos;
    public LluviaDigital(int ancho, int alto) {
        this.ancho = ancho;
        this.alto = alto;
        filas = new double[ancho];
        velocidades = new double[ancho];
        largos = new int[ancho];
        for (int x = 0; x < ancho; x++) {
            reiniciar(x);
            filas[x] = -random.nextInt(alto * 2);
        }
    }

    private void reiniciar(int x) {
        filas[x] = -random.nextInt(8);
        velocidades[x] = 0.3 + random.nextDouble() * 0.8;
        largos[x] = 4 + random.nextInt(alto / 2);
    }

    /**
     * Muestra la lluvia durante cierto tiempo.
     *
     * @param ms      duración en milisegundos
     * @param tono    código de color ANSI para el cuerpo de las gotas
     * @param mensaje texto que aparece en el centro (puede ser null)
     */
    public void mostrar(int ms, String tono, String mensaje) {
        if (!Consola.hayColores()) {
            Consola.linea(mensaje == null ? "[ lluvia de código ]" : mensaje);
            return;
        }
        System.out.print("\033[2J\033[?25l");
        long fin = System.currentTimeMillis() + ms;
        while (System.currentTimeMillis() < fin) {
            System.out.print(cuadro(tono, mensaje));
            System.out.flush();
            for (int x = 0; x < ancho; x += 2) {
                filas[x] += velocidades[x];
                if (filas[x] - largos[x] > alto) {
                    reiniciar(x);
                }
            }
            Consola.dormir(60);
        }
        System.out.print(Consola.RESET + "\033[?25h\033[H\033[2J");
    }

    /** Construye un cuadro completo de la animación. */
    private String cuadro(String tono, String mensaje) {
        StringBuilder sb = new StringBuilder("\033[H");
        int filaMensaje = alto / 2;
        int inicioMensaje = mensaje == null ? -1 : (ancho - mensaje.length() - 4) / 2;
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                // ¿Esta posición pertenece al recuadro del mensaje?
                if (mensaje != null && y == filaMensaje && x >= inicioMensaje
                        && x < inicioMensaje + mensaje.length() + 4) {
                    int i = x - inicioMensaje;
                    char c = (i < 2 || i >= mensaje.length() + 2) ? ' ' : mensaje.charAt(i - 2);
                    sb.append("\033[30;102m").append(c).append(Consola.RESET);
                    continue;
                }
                int cabeza = (int) filas[x];
                int d = cabeza - y; // distancia desde la cabeza de la gota
                if (x % 2 == 0 && d >= 0 && d < largos[x]) {
                    char c = CARACTERES.charAt(random.nextInt(CARACTERES.length()));
                    String col = d == 0 ? Consola.BLANCO : (d < largos[x] / 2 ? tono : Consola.GRIS);
                    sb.append(col).append(c).append(Consola.RESET);
                } else {
                    sb.append(' ');
                }
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
