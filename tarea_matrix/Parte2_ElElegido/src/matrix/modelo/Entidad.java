package matrix.modelo;

import java.util.Random;

import matrix.mundo.Combate;

/**
 * Clase abstracta base de todo lo que puede pelear dentro de la Matrix.
 *
 * DECISIONES DE DISEÑO:
 *  - ENCAPSULAMIENTO: la vida es privada. Nadie puede poner "vida = -50" desde
 *    afuera; solo se modifica con recibirDanio() y curar(), que validan los límites.
 *  - HERENCIA: Elegido y Programa (y sus subclases) heredan vida, ataque y defensa.
 *  - POLIMORFISMO: el método abstracto actuar() lo implementa cada subclase a su
 *    manera. El combate solo llama entidad.actuar(...) sin saber de qué tipo es.
 */
public abstract class Entidad {

    protected static final Random AZAR = new Random();

    private final String nombre;
    private int vida;
    private final int vidaMaxima;
    private int ataque;
    private int defensa;

    protected Entidad(String nombre, int vidaMaxima, int ataque, int defensa) {
        this.nombre = nombre;
        this.vidaMaxima = vidaMaxima;
        this.vida = vidaMaxima;
        this.ataque = ataque;
        this.defensa = defensa;
    }

    /**
     * Lo que hace la entidad en su turno. Cada subclase decide su comportamiento.
     *
     * @return un texto que describe lo que pasó (se muestra en pantalla)
     */
    public abstract String actuar(Entidad objetivo, Combate combate);

    /** Nombre del tipo, por ejemplo "Agente" o "Centinela". */
    public abstract String getTipo();

    /** Color ANSI con el que se muestra esta entidad. */
    public abstract String getColor();

    /**
     * Recibe un golpe. La defensa reduce el daño, pero siempre entra al menos 1.
     *
     * @return el daño que realmente se recibió
     */
    public int recibirDanio(int danio) {
        int real = Math.max(1, danio - defensa);
        vida = Math.max(0, vida - real);
        return real;
    }

    /** Recupera vida sin pasar del máximo. Devuelve cuánto se curó. */
    public int curar(int cantidad) {
        int antes = vida;
        vida = Math.min(vidaMaxima, vida + cantidad);
        return vida - antes;
    }

    public void restaurar() {
        vida = vidaMaxima;
    }

    public boolean estaVivo() {
        return vida > 0;
    }

    /** Daño de un ataque básico: el ataque más un poco de azar. */
    protected int calcularGolpe() {
        return ataque + AZAR.nextInt(Math.max(1, ataque / 2) + 1);
    }

    public String getNombre() {
        return nombre;
    }

    public int getVida() {
        return vida;
    }

    public int getVidaMaxima() {
        return vidaMaxima;
    }

    public int getAtaque() {
        return ataque;
    }

    public int getDefensa() {
        return defensa;
    }

    protected void setAtaque(int ataque) {
        this.ataque = Math.max(1, ataque);
    }

    /** Público porque algunas habilidades (Hackeo) bajan la defensa del enemigo. */
    public void reducirDefensa(int cantidad) {
        this.defensa = Math.max(0, defensa - cantidad);
    }

    protected void setDefensa(int defensa) {
        this.defensa = Math.max(0, defensa);
    }

    @Override
    public String toString() {
        return getNombre() + " (" + getTipo() + ")";
    }
}
