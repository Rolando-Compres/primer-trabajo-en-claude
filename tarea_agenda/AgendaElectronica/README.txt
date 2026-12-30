AGENDA ELECTRÓNICA - Tarea Programación 1 (Tema 6: Base de datos)
Estudiante: Rolando Stalin Campusano Compres
=================================================================

Aplicación de escritorio en Java Swing que guarda eventos en una base de
datos SQLite. Permite Guardar, Actualizar, Borrar y Buscar eventos, que se
muestran en una tabla (JTable).

REQUISITOS
   - JDK 11 o superior.
   - La librería lib/sqlite-jdbc-3.41.2.2.jar (driver JDBC de SQLite; si no está, ver lib/LEEME.txt).
   - No hace falta instalar ningún servidor de base de datos: el archivo
     agenda.db se crea solo la primera vez que se ejecuta el programa.

FORMA 1 - Ejecutar directamente
   Doble clic en AgendaElectronica.jar  (la carpeta lib debe estar al lado)
   o en una terminal:   java -jar AgendaElectronica.jar

FORMA 2 - Compilar desde la terminal
   Windows:      compilar_y_ejecutar.bat
   Linux/macOS:  ./compilar_y_ejecutar.sh

FORMA 3 - NetBeans
   1. File > New Project > Java with Ant > Java Application (sin clase Main).
   2. Copiar la carpeta src/agenda dentro de la carpeta src del proyecto.
   3. Clic derecho en "Libraries" > Add JAR/Folder > elegir lib/sqlite-jdbc-3.41.2.2.jar
   4. Ejecutar la clase agenda.app.Main.

FORMA 4 - Eclipse
   1. File > New > Java Project (desmarcar "Create module-info.java").
   2. Copiar la carpeta src/agenda dentro de la carpeta src del proyecto.
   3. Clic derecho en el proyecto > Build Path > Add External Archives >
      elegir lib/sqlite-jdbc-3.41.2.2.jar
   4. Codificación UTF-8: clic derecho > Properties > Resource > Text file encoding.
   5. Ejecutar la clase agenda.app.Main.

ESTRUCTURA
   src/agenda/app/Main.java                 Punto de entrada
   src/agenda/modelo/Evento.java            Clase Evento (una fila de la tabla)
   src/agenda/modelo/Categoria.java         Categorías de evento (enum)
   src/agenda/datos/ConexionBD.java         Conexión JDBC y creación de la tabla
   src/agenda/datos/EventoDAO.java          Interfaz con las operaciones de BD
   src/agenda/datos/EventoDAOSQLite.java    INSERT, UPDATE, DELETE y SELECT
   src/agenda/vista/VentanaAgenda.java      Ventana principal y menús
   src/agenda/vista/ModeloTablaEventos.java Modelo de la JTable
   src/agenda/vista/DialogoPerfil.java      Ventana "Perfil del estudiante"
   docs/fotos/                              Fotos de la aplicación funcionando

FOTO DE PERFIL (opcional)
   Si coloca una foto llamada foto.jpg o foto.png en la misma carpeta desde
   donde ejecuta el programa, aparecerá en "Información > Perfil del estudiante".
