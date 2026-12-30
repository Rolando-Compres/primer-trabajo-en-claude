package matrix.modelo;

import matrix.mundo.Combate;

/**
 * Bot del dojo de entrenamiento. Es débil y a veces "se traba" (no ataca),
 * porque su función es que el Elegido practique y gane experiencia.
 */
public class BotEntrenamiento extends Programa {

    private static final String[] FRASES = {
        "procesa... procesa... (se ha trabado)",
        "muestra en pantalla: \"Error 404: golpe no encontrado\"",
        "se queda quieto calculando la trayectoria"
    };

    public BotEntrenamiento(int dificultad) {
        super("Bot de entrenamiento v" + dificultad + ".0", 40 + dificultad * 15,
                5 + dificultad * 2, dificultad, 25 + dificultad * 15);
    }

    @Override
    public String actuar(Entidad objetivo, Combate combate) {
        if (AZAR.nextInt(100) < 25) {
            return getNombre() + " " + FRASES[AZAR.nextInt(FRASES.length)] + ".";
        }
        return atacar(objetivo, "una patada de práctica");
    }

    @Override
    public String getTipo() {
        return "Bot";
    }

    @Override
    public String getColor() {
        return matrix.consola.Consola.AZUL;
    }
}
