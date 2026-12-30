PARTE 2 - EL ELEGIDO (Simulador de entrenamiento de la Matrix)
Estudiante: Rolando Stalin Campusano Compres

Juego por turnos en consola: el Elegido entrena en un dojo contra bots,
gana experiencia, sube de nivel, desbloquea habilidades y se enfrenta a
un Centinela y al Agente Smith (que se clona). Gana al completar 3 misiones.

Compilar y ejecutar:
    Windows:      compilar_y_ejecutar.bat
    Linux/macOS:  ./compilar_y_ejecutar.sh
    Manual:
        javac -encoding UTF-8 -d bin src/matrix/*/*.java
        java -cp bin matrix.app.MatrixElegido

    O directamente:  java -jar MatrixElegido.jar

Argumentos opcionales:
    sin-color   para consolas que no muestran colores (por ejemplo, la de NetBeans)
    rapido      quita el efecto de máquina de escribir

NetBeans / Eclipse / IntelliJ:
    Crear un proyecto Java, copiar la carpeta src/matrix dentro de src y
    ejecutar matrix.app.MatrixElegido. Para ver los colores se recomienda la
    terminal de IntelliJ o VS Code, o ejecutar el .jar desde Windows Terminal.

Paquetes:
    matrix.app          MatrixElegido (main)
    matrix.consola      Consola (colores y efectos), Lector (entrada), LluviaDigital
    matrix.modelo       Entidad (abstracta), Elegido, Programa (abstracta),
                        AgenteSmith, Centinela, BotEntrenamiento,
                        Conversable (interfaz), Oraculo
    matrix.habilidades  Habilidad (interfaz), GolpeKungFu, EsquivarBalas,
                        CodigoCurativo, Hackeo, OlaDeCodigo
    matrix.mundo        Combate, SimuladorMatrix
