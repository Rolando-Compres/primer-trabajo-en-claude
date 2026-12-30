package matrix.mundo;

import java.util.ArrayList;
import java.util.List;

import matrix.consola.Consola;
import matrix.consola.Lector;
import matrix.consola.LluviaDigital;
import matrix.habilidades.Habilidad;
import matrix.modelo.AgenteSmith;
import matrix.modelo.BotEntrenamiento;
import matrix.modelo.Centinela;
import matrix.modelo.Conversable;
import matrix.modelo.Elegido;
import matrix.modelo.Oraculo;
import matrix.modelo.Programa;

/**
 * El "mundo": controla el menú principal y las distintas zonas
 * (dojo, misiones, Oráculo). Es la clase que une a todas las demás.
 */
public class SimuladorMatrix {

    private static final int MISIONES_PARA_GANAR = 3;

    private final Lector lector;
    private final LluviaDigital lluvia = new LluviaDigital(80, 22);
    private final Conversable oraculo = new Oraculo();
    private Elegido elegido;

    public SimuladorMatrix(Lector lector) {
        this.lector = lector;
    }

    public void iniciar() {
        lluvia.mostrar(2500, Consola.VERDE, "Despierta...");
        Consola.limpiar();
        mostrarLogo();
        Consola.escribir(Consola.VERDE, "  La Matrix te tiene...");
        Consola.escribir(Consola.VERDE, "  Sigue al conejo blanco.");
        Consola.vacia();
        if (!elegirPastilla()) {
            return;
        }
        String nombre = lector.texto("  ¿Cuál es tu nombre, humano?", "Neo");
        elegido = new Elegido(nombre);
        Consola.escribir(Consola.VERDE, "  Bienvenido al mundo real, " + nombre + ".");
        Consola.escribir(Consola.GRIS, "  Morfeo: \"Primero tienes que entrenar. Luego, vencer a " + MISIONES_PARA_GANAR
                + " programas del sistema.\"");
        lector.pausa();

        while (true) {
            int opcion = menuPrincipal();
            switch (opcion) {
                case 1: dojo(); break;
                case 2: mision(); break;
                case 3: visitarOraculo(); break;
                case 4: verEstado(); break;
                case 5: lluvia.mostrar(4000, Consola.VERDE, "Ves el código de la Matrix"); break;
                default:
                    despedida();
                    return;
            }
            if (elegido.getMisionesCompletadas() >= MISIONES_PARA_GANAR) {
                finalVictoria();
                return;
            }
        }
    }

    // ------------------------------------------------------------ pantallas

    private void mostrarLogo() {
        String[] logo = {
            " ███╗   ███╗ █████╗ ████████╗██████╗ ██╗██╗  ██╗",
            " ████╗ ████║██╔══██╗╚══██╔══╝██╔══██╗██║╚██╗██╔╝",
            " ██╔████╔██║███████║   ██║   ██████╔╝██║ ╚███╔╝ ",
            " ██║╚██╔╝██║██╔══██║   ██║   ██╔══██╗██║ ██╔██╗ ",
            " ██║ ╚═╝ ██║██║  ██║   ██║   ██║  ██║██║██╔╝ ██╗",
            " ╚═╝     ╚═╝╚═╝  ╚═╝   ╚═╝   ╚═╝  ╚═╝╚═╝╚═╝  ╚═╝",
        };
        for (String l : logo) {
            Consola.linea(Consola.VERDE, l);
        }
        Consola.linea(Consola.VERDE_OSCURO, "      S I M U L A D O R   D E   E N T R E N A M I E N T O");
        Consola.vacia();
    }

    /** Pastilla roja = jugar; pastilla azul = salir. */
    private boolean elegirPastilla() {
        Consola.linea("  Morfeo te ofrece dos pastillas:");
        Consola.linea("   " + Consola.color(Consola.ROJO, "1. Pastilla ROJA") + "  - descubrir qué tan profunda es la madriguera");
        Consola.linea("   " + Consola.color(Consola.AZUL, "2. Pastilla AZUL") + "  - despertar en tu cama y creer lo que quieras");
        int p = lector.opcion("  ¿Cuál tomas?", 1, 2);
        if (p == 2) {
            Consola.escribir(Consola.AZUL, "  La historia termina. Despiertas en tu cama... Fin.");
            return false;
        }
        Consola.escribir(Consola.ROJO, "  Tomas la pastilla roja. Todo empieza a deformarse...");
        return true;
    }

    private int menuPrincipal() {
        Consola.limpiar();
        Consola.marco(Consola.VERDE, "CONSTRUCTO DE CARGA - MENÚ PRINCIPAL");
        Consola.linea("  " + Consola.color(Consola.VERDE, elegido.getNombre()) + "  |  Nivel " + elegido.getNivel()
                + "  |  Misiones " + elegido.getMisionesCompletadas() + "/" + MISIONES_PARA_GANAR);
        Consola.linea("  Vida    " + Consola.barra(elegido.getVida(), elegido.getVidaMaxima(), 20, Consola.VERDE));
        Consola.linea("  Energía " + Consola.barra(elegido.getEnergia(), elegido.getEnergiaMaxima(), 20, Consola.CIAN));
        Consola.separador();
        Consola.linea("  1. Dojo de entrenamiento    (pelear con bots y ganar experiencia)");
        Consola.linea("  2. Misión en la Matrix      (enfrentar a un programa del sistema)");
        Consola.linea("  3. Visitar al Oráculo       (consejo + recuperar vida y energía)");
        Consola.linea("  4. Ver estado y habilidades");
        Consola.linea("  5. Ver la lluvia de código");
        Consola.linea("  6. Desconectarse (salir)");
        Consola.separador();
        return lector.opcion("  Elija una opción", 1, 6);
    }

    /** Entrenamiento: si pierde no pasa nada (es una simulación), pero no gana experiencia. */
    private void dojo() {
        Consola.limpiar();
        Consola.marco(Consola.AZUL, "DOJO DE ENTRENAMIENTO");
        Consola.escribir(Consola.AZUL, "  Morfeo: \"¿Crees que eso es aire lo que respiras?\"");
        Consola.linea("  Dificultad del bot:  1. Fácil   2. Normal   3. Difícil");
        int dificultad = lector.opcion("  Elija", 1, 3);
        List<Programa> rivales = new ArrayList<>();
        rivales.add(new BotEntrenamiento(dificultad));
        Combate combate = new Combate(elegido, rivales, lector, true);
        Combate.Resultado r = combate.iniciar();
        if (r == Combate.Resultado.VICTORIA) {
            Consola.escribir(Consola.VERDE, "  ¡Entrenamiento superado!");
            mostrarMensajes(elegido.ganarExperiencia(combate.getExperienciaGanada()));
        } else {
            Consola.escribir(Consola.AMARILLO, "  Fin de la simulación. Morfeo: \"No intentes golpearme, ¡golpéame!\"");
        }
        elegido.restaurar(); // en el dojo las heridas no son reales
        lector.pausa();
    }

    /** Las misiones van aumentando de dificultad: Centinela, Smith y Smith con más clones. */
    private void mision() {
        int numero = elegido.getMisionesCompletadas() + 1;
        Consola.limpiar();
        Consola.marco(Consola.ROJO, "MISIÓN " + numero + " DE " + MISIONES_PARA_GANAR);
        List<Programa> rivales = new ArrayList<>();
        if (numero == 1) {
            Consola.escribir(Consola.MAGENTA, "  Las alarmas suenan: un CENTINELA ha encontrado la nave.");
            rivales.add(new Centinela(numero));
        } else {
            Consola.escribir(Consola.ROJO, "  Un hombre de traje y lentes oscuros se acerca... \"Señor " + elegido.getNombre() + "...\"");
            rivales.add(new AgenteSmith(numero - 1));
        }
        if (elegido.getNivel() < numero + 1) {
            Consola.escribir(Consola.AMARILLO, "  (Aviso del Oráculo: te recomiendo nivel " + (numero + 1) + " para esta misión)");
        }
        lector.pausa();
        Combate combate = new Combate(elegido, rivales, lector, true);
        Combate.Resultado r = combate.iniciar();
        switch (r) {
            case VICTORIA:
                elegido.completarMision();
                Consola.escribir(Consola.VERDE, "  ¡MISIÓN CUMPLIDA!");
                mostrarMensajes(elegido.ganarExperiencia(combate.getExperienciaGanada()));
                break;
            case DERROTA:
                Consola.escribir(Consola.ROJO, "  Te han derrotado... Morfeo te desconecta justo a tiempo.");
                elegido.restaurar();
                break;
            default:
                Consola.escribir(Consola.AMARILLO, "  Escapaste. La misión queda pendiente.");
        }
        lector.pausa();
    }

    private void visitarOraculo() {
        Consola.limpiar();
        Consola.marco(Consola.AMARILLO, "LA COCINA DEL ORÁCULO");
        Consola.escribir(Consola.AMARILLO, "  " + oraculo.getNombre() + ":");
        for (String linea : oraculo.hablar(elegido).split("\n")) {
            Consola.escribir(Consola.AMARILLO, "  " + linea);
        }
        lector.pausa();
    }

    private void verEstado() {
        Consola.limpiar();
        Consola.marco(Consola.VERDE, "ESTADO DEL ELEGIDO");
        Consola.linea("  Nombre:      " + Consola.color(Consola.VERDE, elegido.getNombre()));
        Consola.linea("  Nivel:       " + elegido.getNivel());
        Consola.linea("  Experiencia " + Consola.barra(elegido.getExperiencia(), elegido.getExperienciaPorNivel(), 20, Consola.AMARILLO));
        Consola.linea("  Vida        " + Consola.barra(elegido.getVida(), elegido.getVidaMaxima(), 20, Consola.VERDE));
        Consola.linea("  Energía     " + Consola.barra(elegido.getEnergia(), elegido.getEnergiaMaxima(), 20, Consola.CIAN));
        Consola.linea("  Ataque: " + elegido.getAtaque() + "    Defensa: " + elegido.getDefensa()
                + "    Misiones: " + elegido.getMisionesCompletadas() + "/" + MISIONES_PARA_GANAR);
        Consola.separador();
        Consola.linea("  HABILIDADES:");
        for (Habilidad h : elegido.getTodasLasHabilidades()) {
            boolean lista = h.getNivelRequerido() <= elegido.getNivel();
            String estado = lista ? "[DISPONIBLE]" : "[nivel " + h.getNivelRequerido() + "]  ";
            Consola.linea(lista ? Consola.CIAN : Consola.GRIS,
                    String.format("   %s %-18s %2d energía - %s", estado, h.getNombre(), h.getCostoEnergia(), h.getDescripcion()));
        }
        lector.pausa();
    }

    private void finalVictoria() {
        lluvia.mostrar(3000, Consola.VERDE, "Ahora ves la Matrix tal como es");
        Consola.limpiar();
        Consola.marco(Consola.AMARILLO, "¡ERES EL ELEGIDO!");
        Consola.escribir(Consola.VERDE, "  " + elegido.getNombre() + " detiene las balas con una mano.");
        Consola.escribir(Consola.VERDE, "  Venciste a " + MISIONES_PARA_GANAR + " programas y alcanzaste el nivel " + elegido.getNivel() + ".");
        Consola.escribir(Consola.VERDE, "  Fin de la simulación. Gracias por jugar.");
    }

    private void despedida() {
        Consola.escribir(Consola.VERDE, "  Te desconectas de la Matrix. Hasta pronto, " + elegido.getNombre() + ".");
    }

    private void mostrarMensajes(List<String> mensajes) {
        for (String m : mensajes) {
            Consola.escribir(Consola.VERDE, "  " + m);
        }
    }
}
