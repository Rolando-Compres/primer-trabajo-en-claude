package matrix.habilidades;

import matrix.modelo.Elegido;
import matrix.modelo.Entidad;
import matrix.mundo.Combate;

/** "Ya sé kung fu." Golpe fuerte: el doble del ataque normal. */
public class GolpeKungFu implements Habilidad {

    @Override
    public String getNombre() {
        return "Golpe de Kung Fu";
    }

    @Override
    public String getDescripcion() {
        return "Combo de golpes que hace el doble de daño.";
    }

    @Override
    public int getCostoEnergia() {
        return 15;
    }

    @Override
    public int getNivelRequerido() {
        return 1;
    }

    @Override
    public String usar(Elegido elegido, Entidad objetivo, Combate combate) {
        int danio = objetivo.recibirDanio(elegido.getAtaque() * 2 + 4);
        return "\"Ya sé kung fu.\" " + elegido.getNombre() + " lanza un combo a "
                + objetivo.getNombre() + ": " + danio + " de daño.";
    }
}
