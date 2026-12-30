package agenda.datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import agenda.modelo.Categoria;
import agenda.modelo.Evento;

/**
 * Implementación de {@link EventoDAO} para SQLite usando JDBC.
 * Todas las consultas usan PreparedStatement para evitar errores
 * con comillas y ataques de inyección SQL.
 */
public class EventoDAOSQLite implements EventoDAO {

    private static final String COLUMNAS = "id, titulo, fecha, hora, lugar, categoria, descripcion";

    private final ConexionBD conexion;

    public EventoDAOSQLite(ConexionBD conexion) {
        this.conexion = conexion;
    }

    @Override
    public void guardar(Evento e) throws SQLException {
        String sql = "INSERT INTO eventos (titulo, fecha, hora, lugar, categoria, descripcion) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            asignarParametros(ps, e);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    e.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public boolean actualizar(Evento e) throws SQLException {
        String sql = "UPDATE eventos SET titulo = ?, fecha = ?, hora = ?, lugar = ?, "
                + "categoria = ?, descripcion = ? WHERE id = ?";
        try (Connection con = conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            asignarParametros(ps, e);
            ps.setInt(7, e.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean borrar(int id) throws SQLException {
        String sql = "DELETE FROM eventos WHERE id = ?";
        try (Connection con = conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Evento> listarTodos() throws SQLException {
        return buscar(null, null, null, null);
    }

    @Override
    public List<Evento> buscar(String texto, LocalDate desde, LocalDate hasta, Categoria categoria)
            throws SQLException {
        // La consulta se arma según los filtros que el usuario haya llenado
        StringBuilder sql = new StringBuilder("SELECT " + COLUMNAS + " FROM eventos WHERE 1 = 1");
        List<String> parametros = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            sql.append(" AND (titulo LIKE ? OR lugar LIKE ? OR descripcion LIKE ?)");
            String patron = "%" + texto.trim() + "%";
            parametros.add(patron);
            parametros.add(patron);
            parametros.add(patron);
        }
        if (desde != null) {
            sql.append(" AND fecha >= ?");
            parametros.add(desde.toString());
        }
        if (hasta != null) {
            sql.append(" AND fecha <= ?");
            parametros.add(hasta.toString());
        }
        if (categoria != null) {
            sql.append(" AND categoria = ?");
            parametros.add(categoria.name());
        }
        sql.append(" ORDER BY fecha, hora");

        List<Evento> lista = new ArrayList<>();
        try (Connection con = conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setString(i + 1, parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(leerFila(rs));
                }
            }
        }
        return lista;
    }

    @Override
    public int contar() throws SQLException {
        try (Connection con = conexion.conectar();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM eventos")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /** Coloca los datos del evento en los 6 primeros "?" de la consulta. */
    private void asignarParametros(PreparedStatement ps, Evento e) throws SQLException {
        ps.setString(1, e.getTitulo());
        ps.setString(2, e.getFecha().toString());            // AAAA-MM-DD
        ps.setString(3, e.getHora().format(Evento.FORMATO_HORA)); // HH:MM
        ps.setString(4, e.getLugar());
        ps.setString(5, e.getCategoria().name());
        ps.setString(6, e.getDescripcion());
    }

    /** Convierte la fila actual del ResultSet en un objeto Evento. */
    private Evento leerFila(ResultSet rs) throws SQLException {
        Evento e = new Evento();
        e.setId(rs.getInt("id"));
        e.setTitulo(rs.getString("titulo"));
        e.setFecha(LocalDate.parse(rs.getString("fecha")));
        e.setHora(LocalTime.parse(rs.getString("hora")));
        e.setLugar(rs.getString("lugar"));
        e.setCategoria(Categoria.desdeTexto(rs.getString("categoria")));
        e.setDescripcion(rs.getString("descripcion"));
        return e;
    }
}
