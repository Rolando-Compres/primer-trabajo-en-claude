SISTEMA DE GESTIÓN DE BIBLIOTECA - Java Swing
=============================================

Requisitos: JDK 11 o superior (probado con JDK 21).

FORMA 1 - Ejecutar directamente (sin compilar)
   Doble clic en GestionBiblioteca.jar
   o en una terminal:   java -jar GestionBiblioteca.jar

FORMA 2 - Compilar desde la terminal
   Windows:      compilar_y_ejecutar.bat
   Linux/macOS:  ./compilar_y_ejecutar.sh

FORMA 3 - Eclipse / NetBeans / IntelliJ
   1. Crear un proyecto Java nuevo llamado "GestionBiblioteca".
   2. Copiar la carpeta "src/biblioteca" dentro de la carpeta "src" del proyecto.
   3. Asegurarse de que la codificación del proyecto sea UTF-8
      (Eclipse: clic derecho en el proyecto > Properties > Resource > Text file encoding).
   4. Ejecutar la clase biblioteca.app.Main.

Estructura de paquetes
   biblioteca.app           -> Main (punto de entrada)
   biblioteca.modelo        -> Entidades: EntidadBase, Persona, Autor, Libro, Genero, interfaces
   biblioteca.persistencia  -> Repositorios genéricos y guardado/carga en archivos
   biblioteca.servicio      -> Lógica de negocio, validaciones y filtros de búsqueda
   biblioteca.vista         -> Interfaz gráfica Swing (ventana, paneles, tablas, diálogos)

Carpeta docs/
   diagramas/  -> diagramas de clases (PNG y SVG)
   capturas/   -> capturas de pantalla de la aplicación funcionando

Al iniciar, si existe "biblioteca.dat" en la carpeta de trabajo se carga;
si no, se cargan datos de ejemplo (6 autores y 10 libros).
