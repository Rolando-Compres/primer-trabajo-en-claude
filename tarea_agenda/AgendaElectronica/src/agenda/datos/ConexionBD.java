package agenda.datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Se encarga de abrir la conexión con la base de datos SQLite
 * y de crear la tabla "eventos" si todavía no existe.
 *
 * SQLite guarda toda la base de datos en un solo archivo (agenda.db),
 * por lo que no hace falta instalar ningún servidor.
 */
public class ConexionBD {

    private static final String ARCHIVO_POR_DEFECTO = "agenda.db";

    private final String url;

    /** Usa el archivo agenda.db en la carpeta donde se ejecuta el programa. */
    public ConexionBD() {
        this(ARCHIVO_POR_DEFECTO);
    }

    /** Permite indicar otro archivo (útil para pruebas). */
    public ConexionBD(String archivo) {
        this.url = "jdbc:sqlite:" + archivo;
    }

    /** Abre una conexión nueva. Debe cerrarse después de usarla (try-with-resources). */
    public Connection conectar() throws SQLException {
        return DriverManager.getConnection(url);
    }

    /** Crea la tabla de eventos si no existe. */
    public void crearTablas() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS eventos ("
                + " id          INTEGER PRIMARY KEY AUTOINCREMENT,"
                + " titulo      TEXT NOT NULL,"
                + " fecha       TEXT NOT NULL,"      // formato AAAA-MM-DD
                + " hora        TEXT NOT NULL,"      // formato HH:MM
                + " lugar       TEXT,"
                + " categoria   TEXT NOT NULL,"
                + " descripcion TEXT"
                + ")";
        try (Connection con = conectar(); Statement st = con.createStatement()) {
            st.execute(sql);
        }
    }

    public String getUrl() {
        return url;
    }
}
