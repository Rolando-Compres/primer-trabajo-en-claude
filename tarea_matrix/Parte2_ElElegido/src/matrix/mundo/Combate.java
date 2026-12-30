package matrix.mundo;

import java.util.ArrayList;
import java.util.List;

import matrix.consola.Consola;
import matrix.consola.Lector;
import matrix.habilidades.Habilidad;
import matrix.modelo.Elegido;
import matrix.modelo.Entidad;
import matrix.modelo.Programa;

/**
 * Combate por turnos entre el Elegido y uno o varios programas.
 *
 * POLIMORFISMO EN ACCIÓN: en el turno de los enemigos se recorre la lista
 * de Programa y se llama enemigo.actuar(...). Un Agente Smith puede clonarse,
 * un Centinela cargar su pulso EMP y un bot trabarse, pero este código no
 * necesita saberlo.
 */
public class Combate {

    /** Resultado del combate. */
    public enum Resultado { VICTORIA, DERROTA, HUIDA }

    private final Elegido elegido;
    private final List<Programa> enemigos = new ArrayList<>();
    private final List<Programa> pendientes = new ArrayList<>(); // clones que entran al final del turno
    private final Lector lector;
    private final boolean sePuedeHuir;
    private int ronda;
    private int experienciaGanada;

    public Combate(Elegido elegido, List<Programa> enemigos, Lector lector, boolean sePuedeHuir) {
        this.elegido = elegido;
        this.enemigos.addAll(enemigos);
        this.lector = lector;
        this.sePuedeHuir = sePuedeHuir;
    }

    /** Ejecuta el combate completo y devuelve cómo terminó. */
    public Resultado iniciar() {
        while (elegido.estaVivo() && !enemigos.isEmpty()) {
            ronda++;
            mostrarEstado();
            if (!turnoDelElegido()) {
                return Resultado.HUIDA;
            }
            retirarDerrotados();
            if (enemigos.isEmpty()) {
                break;
            }
            Consola.dormir(300);
            for (Programa enemigo : new ArrayList<>(enemigos)) {   // copia: Smith puede agregar clones
                if (elegido.estaVivo()) {
                    Consola.escribir(enemigo.getColor(), "  " + enemigo.actuar(elegido, this));
                }
            }
            enemigos.addAll(pendientes);
            pendientes.clear();
            elegido.setEsquivando(false);
            if (elegido.estaVivo()) {
                lector.pausa();
            }
        }
        Consola.vacia();
        return elegido.estaVivo() ? Resultado.VICTORIA : Resultado.DERROTA;
    }

    private void mostrarEstado() {
        Consola.limpiar();
        Consola.marco(Consola.VERDE, "COMBATE  -  RONDA " + ronda);
        Consola.linea(Consola.color(Consola.VERDE, String.format("  %-26s", elegido.getNombre() + " (Nv " + elegido.getNivel() + ")"))
                + " Vida    " + Consola.barra(elegido.getVida(), elegido.getVidaMaxima(), 20, Consola.VERDE));
        Consola.linea(String.format("  %-26s", "") + " Energía " + Consola.barra(elegido.getEnergia(), elegido.getEnergiaMaxima(), 20, Consola.CIAN));
        Consola.linea(Consola.VERDE_OSCURO, "                    ─────  VS  ─────");
        for (int i = 0; i < enemigos.size(); i++) {
            Programa e = enemigos.get(i);
            Consola.linea(Consola.color(e.getColor(), String.format("  %d. %-23s", i + 1, e.getNombre()))
                    + " Vida    " + Consola.barra(e.getVida(), e.getVidaMaxima(), 20, e.getColor()));
        }
        Consola.separador();
    }

    /** Turno del jugador. Devuelve false si decidió huir. */
    private boolean turnoDelElegido() {
        Consola.linea("  1. Atacar      2. Usar habilidad" + (sePuedeHuir ? "      3. Huir (tomar el teléfono)" : ""));
        int opcion = lector.opcion("  ¿Qué hace el Elegido?", 1, sePuedeHuir ? 3 : 2);
        if (opcion == 3) {
            Consola.escribir(Consola.AMARILLO, "  Corres hacia un teléfono que suena... ¡logras salir de la Matrix!");
            return false;
        }
        if (opcion == 2) {
            return usarHabilidad();
        }
        Consola.escribir(Consola.VERDE, "  " + elegido.actuar(elegirObjetivo(), this));
        return true;
    }

    private boolean usarHabilidad() {
        List<Habilidad> disponibles = elegido.getHabilidadesDisponibles();
        Consola.linea(Consola.CIAN, "  Habilidades (energía actual: " + elegido.getEnergia() + "):");
        for (int i = 0; i < disponibles.size(); i++) {
            Habilidad h = disponibles.get(i);
            String texto = String.format("   %d. %-18s %2d energía - %s", i + 1, h.getNombre(),
                    h.getCostoEnergia(), h.getDescripcion());
            Consola.linea(h.getCostoEnergia() <= elegido.getEnergia() ? Consola.CIAN : Consola.GRIS, texto);
        }
        Consola.linea("   0. Volver (atacar normalmente)");
        int n = lector.opcion("  Habilidad", 0, disponibles.size());
        if (n == 0) {
            Consola.escribir(Consola.VERDE, "  " + elegido.actuar(elegirObjetivo(), this));
            return true;
        }
        Habilidad h = disponibles.get(n - 1);
        if (!elegido.gastarEnergia(h.getCostoEnergia())) {
            Consola.escribir(Consola.ROJO, "  ¡No tienes suficiente energía! Pierdes el turno concentrándote.");
            return true;
        }
        Consola.escribir(Consola.CIAN, "  " + h.usar(elegido, elegirObjetivo(), this));
        return true;
    }

    /** Si hay varios enemigos, el jugador elige a cuál atacar. */
    private Entidad elegirObjetivo() {
        if (enemigos.size() == 1) {
            return enemigos.get(0);
        }
        int n = lector.opcion("  ¿A qué enemigo (1-" + enemigos.size() + ")?", 1, enemigos.size());
        return enemigos.get(n - 1);
    }

    private void retirarDerrotados() {
        for (Programa e : new ArrayList<>(enemigos)) {
            if (!e.estaVivo()) {
                enemigos.remove(e);
                experienciaGanada += e.getRecompensaExperiencia();
                Consola.escribir(Consola.AMARILLO, "  >> " + e.getNombre() + " ha sido BORRADO de la Matrix.");
            }
        }
    }

    // ---- Métodos que usan los enemigos y las habilidades ----

    /** Un enemigo (Smith) agrega un aliado; entra al combate al final del turno. */
    public void agregarEnemigo(Programa nuevo) {
        pendientes.add(nuevo);
    }

    /** Cuenta cuántos enemigos de cierta clase hay (incluye los que están por entrar). */
    public int contarEnemigos(Class<? extends Programa> tipo) {
        int n = 0;
        for (Programa p : enemigos) {
            if (tipo.isInstance(p)) {
                n++;
            }
        }
        for (Programa p : pendientes) {
            if (tipo.isInstance(p)) {
                n++;
            }
        }
        return n;
    }

    public List<Programa> getEnemigos() {
        return new ArrayList<>(enemigos);
    }

    public int getExperienciaGanada() {
        return experienciaGanada;
    }
}
