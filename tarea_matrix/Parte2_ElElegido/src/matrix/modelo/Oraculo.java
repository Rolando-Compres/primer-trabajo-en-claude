package matrix.modelo;

import java.util.Random;

/**
 * El Oráculo: da consejos según el estado del Elegido y le regala una galleta
 * que recupera vida y energía. Implementa Conversable (no hereda de Entidad
 * porque no pelea).
 */
public class Oraculo implements Conversable {

    private static final String[] CONSEJOS = {
        "No hay cuchara. Lo que se dobla eres tú.",
        "Saber el camino no es lo mismo que recorrerlo.",
        "El Agente Smith se multiplica. Acaba rápido con el original.",
        "Cuando el Centinela brille, prepárate para esquivar.",
        "Entrenar en el dojo nunca es tiempo perdido.",
        "Tú ya tomaste la decisión. Ahora tienes que entender por qué."
    };

    private final Random random = new Random();

    @Override
    public String getNombre() {
        return "El Oráculo";
    }

    @Override
    public String hablar(Elegido elegido) {
        StringBuilder sb = new StringBuilder();
        sb.append("\"Hola, ").append(elegido.getNombre()).append(". Toma una galleta, recién horneada.\"\n");
        int vida = elegido.curar(elegido.getVidaMaxima());
        int energia = elegido.recuperarEnergia(elegido.getEnergiaMaxima());
        sb.append("   (Recuperas ").append(vida).append(" de vida y ").append(energia).append(" de energía)\n");
        if (elegido.getNivel() < 2) {
            sb.append("\"Aún no estás listo. Entrena en el dojo antes de buscar a los agentes.\"\n");
        } else if (elegido.getMisionesCompletadas() == 0) {
            sb.append("\"Ya puedes enfrentarte a tu primera misión. Ten cuidado.\"\n");
        }
        sb.append("\"").append(CONSEJOS[random.nextInt(CONSEJOS.length)]).append("\"");
        return sb.toString();
    }
}
