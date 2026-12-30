package matrix.habilidades;

import matrix.modelo.Elegido;
import matrix.modelo.Entidad;
import matrix.mundo.Combate;

/** Reescribe su propio código para recuperar el 40 % de la vida. */
public class CodigoCurativo implements Habilidad {

    @Override
    public String getNombre() {
        return "Código curativo";
    }

    @Override
    public String getDescripcion() {
        return "Recupera el 40% de la vida máxima.";
    }

    @Override
    public int getCostoEnergia() {
        return 25;
    }

    @Override
    public int getNivelRequerido() {
        return 2;
    }

    @Override
    public String usar(Elegido elegido, Entidad objetivo, Combate combate) {
        int curado = elegido.curar(elegido.getVidaMaxima() * 40 / 100);
        return elegido.getNombre() + " reescribe su código y recupera " + curado + " de vida.";
    }
}
