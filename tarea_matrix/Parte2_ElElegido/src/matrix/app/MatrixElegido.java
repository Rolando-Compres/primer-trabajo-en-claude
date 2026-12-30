package matrix.app;

import matrix.consola.Consola;
import matrix.consola.Lector;
import matrix.mundo.SimuladorMatrix;

/**
 * PARTE 2 - EL ELEGIDO
 * Simulador de entrenamiento de la Matrix (versión personalizada).
 *
 * Ejecutar (desde la carpeta "bin" o con el classpath correspondiente):
 *    java matrix.app.MatrixElegido
 * Argumentos opcionales:
 *    sin-color  -> para consolas que no muestran colores ANSI
 *    rapido     -> desactiva el efecto de máquina de escribir
 *    eco        -> repite en pantalla lo que se lee (cuando la entrada viene de un archivo)
 */
public final class MatrixElegido {

    private MatrixElegido() {
    }

    public static void main(String[] args) {
        boolean eco = false;
        for (String a : args) {
            if (a.equalsIgnoreCase("sin-color")) {
                Consola.setColores(false);
            } else if (a.equalsIgnoreCase("rapido")) {
                Consola.setRetardoEscritura(0);
            } else if (a.equalsIgnoreCase("eco")) {
                eco = true;
            }
        }
        new SimuladorMatrix(new Lector(eco)).iniciar();
    }
}
