package matrix.habilidades;

import matrix.modelo.Elegido;
import matrix.modelo.Entidad;
import matrix.mundo.Combate;

/** Habilidad definitiva: golpea a TODOS los enemigos del combate a la vez. */
public class OlaDeCodigo implements Habilidad {

    @Override
    public String getNombre() {
        return "Ola de código";
    }

    @Override
    public String getDescripcion() {
        return "Ve el código verde y golpea a TODOS los enemigos.";
    }

    @Override
    public int getCostoEnergia() {
        return 40;
    }

    @Override
    public int getNivelRequerido() {
        return 4;
    }

    @Override
    public String usar(Elegido elegido, Entidad objetivo, Combate combate) {
        StringBuilder sb = new StringBuilder(elegido.getNombre()
                + " ve la Matrix como lo que es: código. Una ola verde sale de sus manos...");
        for (Entidad enemigo : combate.getEnemigos()) {
            int danio = enemigo.recibirDanio(elegido.getAtaque() * 2);
            sb.append("\n     -> ").append(enemigo.getNombre()).append(" recibe ").append(danio).append(" de daño");
        }
        return sb.toString();
    }
}
