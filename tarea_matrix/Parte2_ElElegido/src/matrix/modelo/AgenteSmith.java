package matrix.modelo;

import matrix.mundo.Combate;

/**
 * El Agente Smith: su comportamiento especial es CLONARSE.
 * Con cierta probabilidad crea una copia de sí mismo que se une al combate.
 * Es el ejemplo más claro de polimorfismo: el combate llama actuar() igual
 * que con cualquier enemigo, pero Smith puede cambiar el propio combate.
 */
public class AgenteSmith extends Programa {

    private final int maxClones;
    private final boolean esClon;

    /** Crea al Smith original. */
    public AgenteSmith(int nivelMision) {
        super("Agente Smith", 70 + nivelMision * 25, 9 + nivelMision * 3, 3 + nivelMision, 60 + nivelMision * 30);
        this.maxClones = nivelMision;
        this.esClon = false;
    }

    /** Constructor privado para los clones: son más débiles que el original. */
    private AgenteSmith(String nombre, int vida, int ataque) {
        super(nombre, vida, ataque, 1, 15);
        this.maxClones = 0;
        this.esClon = true;
    }

    @Override
    public String actuar(Entidad objetivo, Combate combate) {
        int clonesActuales = combate.contarEnemigos(AgenteSmith.class) - 1;
        if (!esClon && clonesActuales < maxClones && AZAR.nextInt(100) < 35) {
            AgenteSmith clon = new AgenteSmith("Smith (clon " + (clonesActuales + 1) + ")",
                    getVidaMaxima() / 3, Math.max(4, getAtaque() / 2));
            combate.agregarEnemigo(clon);
            return getNombre() + ": \"Yo... también... yo.\"  ¡Se ha CLONADO! Aparece " + clon.getNombre() + ".";
        }
        return atacar(objetivo, esClon ? "un golpe coordinado" : "un puñetazo de Agente");
    }

    @Override
    public String getTipo() {
        return esClon ? "Clon" : "Agente";
    }

    @Override
    public String getColor() {
        return matrix.consola.Consola.ROJO;
    }
}
