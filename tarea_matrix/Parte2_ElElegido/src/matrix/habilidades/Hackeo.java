package matrix.habilidades;

import matrix.modelo.Elegido;
import matrix.modelo.Entidad;
import matrix.mundo.Combate;

/** Hackea al enemigo: le baja la defensa de forma permanente y le roba energía. */
public class Hackeo implements Habilidad {

    @Override
    public String getNombre() {
        return "Hackeo";
    }

    @Override
    public String getDescripcion() {
        return "Baja 3 de defensa al enemigo y roba 15 de energía.";
    }

    @Override
    public int getCostoEnergia() {
        return 10;
    }

    @Override
    public int getNivelRequerido() {
        return 3;
    }

    @Override
    public String usar(Elegido elegido, Entidad objetivo, Combate combate) {
        objetivo.reducirDefensa(3);
        int robada = elegido.recuperarEnergia(15);
        return elegido.getNombre() + " hackea a " + objetivo.getNombre() + ": su defensa baja a "
                + objetivo.getDefensa() + " y roba " + robada + " de energía.";
    }
}
