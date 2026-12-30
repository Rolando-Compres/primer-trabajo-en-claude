package matrix.habilidades;

import matrix.modelo.Elegido;
import matrix.modelo.Entidad;
import matrix.mundo.Combate;

/**
 * Interfaz que representa una habilidad especial del Elegido.
 *
 * DECISIÓN DE DISEÑO: se usa una INTERFAZ (y no un "if" gigante con todos los
 * poderes) para que agregar una habilidad nueva sea tan fácil como crear una
 * clase que la implemente. El combate usa POLIMORFISMO: llama habilidad.usar()
 * sin saber cuál es.
 */
public interface Habilidad {

    String getNombre();

    String getDescripcion();

    /** Energía que se gasta al usarla. */
    int getCostoEnergia();

    /** Nivel mínimo del Elegido para poder usarla. */
    int getNivelRequerido();

    /**
     * Ejecuta la habilidad (la energía ya fue descontada por el combate).
     *
     * @return texto con el resultado
     */
    String usar(Elegido elegido, Entidad objetivo, Combate combate);
}
