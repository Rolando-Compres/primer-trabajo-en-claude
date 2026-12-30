package matrix.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import matrix.consola.Consola;
import matrix.habilidades.CodigoCurativo;
import matrix.habilidades.EsquivarBalas;
import matrix.habilidades.GolpeKungFu;
import matrix.habilidades.Habilidad;
import matrix.habilidades.Hackeo;
import matrix.habilidades.OlaDeCodigo;
import matrix.mundo.Combate;

/**
 * El jugador. Hereda de Entidad y agrega:
 *  - ENERGÍA, que gastan las habilidades.
 *  - NIVEL y EXPERIENCIA: al subir de nivel mejora y desbloquea habilidades.
 *  - Una lista de habilidades (objetos que implementan la interfaz Habilidad).
 */
public class Elegido extends Entidad {

    private static final int EXPERIENCIA_POR_NIVEL = 100;
    private static final int NIVEL_MAXIMO = 5;

    private int energia;
    private int energiaMaxima;
    private int nivel = 1;
    private int experiencia;
    private int misionesCompletadas;
    private boolean esquivando;
    private final List<Habilidad> todasLasHabilidades = new ArrayList<>();

    public Elegido(String nombre) {
        super(nombre, 100, 10, 3);
        this.energiaMaxima = 60;
        this.energia = energiaMaxima;
        // Se registran todas; cada una indica desde qué nivel se puede usar
        todasLasHabilidades.add(new GolpeKungFu());
        todasLasHabilidades.add(new EsquivarBalas());
        todasLasHabilidades.add(new CodigoCurativo());
        todasLasHabilidades.add(new Hackeo());
        todasLasHabilidades.add(new OlaDeCodigo());
    }

    /** Ataque básico del Elegido (no gasta energía y recupera un poco). */
    @Override
    public String actuar(Entidad objetivo, Combate combate) {
        int danio = objetivo.recibirDanio(calcularGolpe());
        recuperarEnergia(5);
        return getNombre() + " golpea a " + objetivo.getNombre() + " y causa " + danio
                + " de daño. (+5 energía)";
    }

    /** Solo las habilidades que ya se desbloquearon según el nivel. */
    public List<Habilidad> getHabilidadesDisponibles() {
        List<Habilidad> lista = new ArrayList<>();
        for (Habilidad h : todasLasHabilidades) {
            if (h.getNivelRequerido() <= nivel) {
                lista.add(h);
            }
        }
        return lista;
    }

    public List<Habilidad> getTodasLasHabilidades() {
        return Collections.unmodifiableList(todasLasHabilidades);
    }

    /**
     * Suma experiencia y sube de nivel si corresponde.
     *
     * @return mensajes para mostrar (por ejemplo, habilidades desbloqueadas)
     */
    public List<String> ganarExperiencia(int cantidad) {
        List<String> mensajes = new ArrayList<>();
        experiencia += cantidad;
        mensajes.add("+" + cantidad + " de experiencia.");
        while (experiencia >= EXPERIENCIA_POR_NIVEL && nivel < NIVEL_MAXIMO) {
            experiencia -= EXPERIENCIA_POR_NIVEL;
            nivel++;
            setAtaque(getAtaque() + 3);
            setDefensa(getDefensa() + 1);
            energiaMaxima += 10;
            restaurar();
            energia = energiaMaxima;
            mensajes.add(Consola.color(Consola.AMARILLO, "¡SUBISTE AL NIVEL " + nivel
                    + "! Ataque +3, defensa +1, energía máxima +10."));
            for (Habilidad h : todasLasHabilidades) {
                if (h.getNivelRequerido() == nivel) {
                    mensajes.add(Consola.color(Consola.CIAN, "Nueva habilidad desbloqueada: " + h.getNombre()
                            + " - " + h.getDescripcion()));
                }
            }
        }
        if (nivel == NIVEL_MAXIMO) {
            experiencia = Math.min(experiencia, EXPERIENCIA_POR_NIVEL);
        }
        return mensajes;
    }

    public boolean gastarEnergia(int cantidad) {
        if (energia < cantidad) {
            energia = 0;
            return false;
        }
        energia -= cantidad;
        return true;
    }

    public int recuperarEnergia(int cantidad) {
        int antes = energia;
        energia = Math.min(energiaMaxima, energia + cantidad);
        return energia - antes;
    }

    public void completarMision() {
        misionesCompletadas++;
    }

    @Override
    public String getTipo() {
        return "El Elegido";
    }

    @Override
    public String getColor() {
        return Consola.VERDE;
    }

    public int getEnergia() {
        return energia;
    }

    public int getEnergiaMaxima() {
        return energiaMaxima;
    }

    public int getNivel() {
        return nivel;
    }

    public int getExperiencia() {
        return experiencia;
    }

    public int getExperienciaPorNivel() {
        return EXPERIENCIA_POR_NIVEL;
    }

    public int getMisionesCompletadas() {
        return misionesCompletadas;
    }

    public boolean isEsquivando() {
        return esquivando;
    }

    public void setEsquivando(boolean esquivando) {
        this.esquivando = esquivando;
    }
}
