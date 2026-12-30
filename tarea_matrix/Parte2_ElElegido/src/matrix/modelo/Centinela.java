package matrix.modelo;

import matrix.mundo.Combate;

/**
 * Centinela: máquina cazadora. Cada 3 turnos carga un PULSO EMP que causa
 * mucho daño y le quita energía al Elegido. Avisa un turno antes,
 * así el jugador puede prepararse (por ejemplo, usando Esquivar balas).
 */
public class Centinela extends Programa {

    private int turno;

    public Centinela(int nivelMision) {
        super("Centinela", 60 + nivelMision * 20, 8 + nivelMision * 2, 2 + nivelMision, 50 + nivelMision * 25);
    }

    @Override
    public String actuar(Entidad objetivo, Combate combate) {
        turno++;
        if (turno % 3 == 2) {
            return getNombre() + " empieza a cargar un PULSO EMP... ¡sus tentáculos brillan!";
        }
        if (turno % 3 == 0) {
            if (objetivo instanceof Elegido) {
                Elegido elegido = (Elegido) objetivo;
                if (elegido.isEsquivando()) {
                    return "¡PULSO EMP! ...pero el Elegido salta a tiempo y no le alcanza.";
                }
                elegido.gastarEnergia(20);
            }
            int danio = objetivo.recibirDanio(calcularGolpe() * 2);
            return "¡PULSO EMP! Causa " + danio + " de daño y drena 20 de energía.";
        }
        return atacar(objetivo, "sus tentáculos");
    }

    @Override
    public String getTipo() {
        return "Máquina";
    }

    @Override
    public String getColor() {
        return matrix.consola.Consola.MAGENTA;
    }
}
