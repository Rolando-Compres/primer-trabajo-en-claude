package matrix.modelo;

/**
 * Un "programa" es cualquier ser artificial de la Matrix (agentes, centinelas,
 * bots de entrenamiento). Es abstracta porque no existe un programa genérico:
 * siempre es de algún tipo concreto.
 *
 * Agrega a Entidad la experiencia que gana el Elegido al vencerlo.
 */
public abstract class Programa extends Entidad {

    private final int recompensaExperiencia;

    protected Programa(String nombre, int vida, int ataque, int defensa, int recompensaExperiencia) {
        super(nombre, vida, ataque, defensa);
        this.recompensaExperiencia = recompensaExperiencia;
    }

    public int getRecompensaExperiencia() {
        return recompensaExperiencia;
    }

    /** Ataque básico común a todos los programas (las subclases pueden usarlo). */
    protected String atacar(Entidad objetivo, String nombreAtaque) {
        if (objetivo instanceof Elegido && ((Elegido) objetivo).isEsquivando()) {
            return getNombre() + " usa " + nombreAtaque + "... ¡pero el Elegido lo esquiva en cámara lenta!";
        }
        int danio = objetivo.recibirDanio(calcularGolpe());
        return getNombre() + " usa " + nombreAtaque + " y causa " + danio + " de daño.";
    }
}
