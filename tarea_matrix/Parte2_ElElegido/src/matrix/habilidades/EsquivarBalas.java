package matrix.habilidades;

import matrix.modelo.Elegido;
import matrix.modelo.Entidad;
import matrix.mundo.Combate;

/** Tiempo bala: durante este turno ningún enemigo logra golpear al Elegido. */
public class EsquivarBalas implements Habilidad {

    @Override
    public String getNombre() {
        return "Esquivar balas";
    }

    @Override
    public String getDescripcion() {
        return "Cámara lenta: esquiva todo este turno.";
    }

    @Override
    public int getCostoEnergia() {
        return 20;
    }

    @Override
    public int getNivelRequerido() {
        return 1;
    }

    @Override
    public String usar(Elegido elegido, Entidad objetivo, Combate combate) {
        elegido.setEsquivando(true); // el combate lo desactiva al final del turno
        return elegido.getNombre() + " se inclina hacia atrás... el tiempo se vuelve lento.";
    }
}
