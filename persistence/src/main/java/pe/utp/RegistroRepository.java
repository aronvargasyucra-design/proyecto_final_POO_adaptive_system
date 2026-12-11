package pe.utp;

import java.nio.file.*;
import java.sql.*;
import java.util.*;
import java.io.IOException;

/** Una conexión por sesión. Las sentencias parametrizadas separan valores y SQL. */
public final class RegistroRepository implements Repository<Registro,Long>, AutoCloseable {
    private final Connection db;
    public RegistroRepository(String url, Path schema) throws SQLException, IOException {
        String sql = Files.readString(schema);
        db = DriverManager.getConnection(url, System.getenv().getOrDefault("DOC_USER","sa"),
            System.getenv().getOrDefault("DOC_PASSWORD",""));
        try (var st = db.createStatement()) { st.execute(sql); }
        catch (SQLException e) { db.close(); throw e; }
    }
    public Long guardar(Registro r) throws SQLException {
        String sql = "INSERT INTO historial(fecha,nombre,bytes_doc,anterior,plugin,motivo,tiempo,resultado,nota) VALUES(?,?,?,?,?,?,?,?,?)";
        try (var st = db.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
            st.setString(1,r.fecha());
            st.setString(2,r.nombre());
            st.setInt(3,r.bytes());
            st.setLong(4,r.previa());
            st.setString(5,r.plugin());
            st.setString(6,r.motivo());
            st.setLong(7,r.tiempo());
            st.setString(8,r.resultado());
            st.setString(9,r.nota());
            st.executeUpdate();
            try (var rs = st.getGeneratedKeys()) {
                if (!rs.next()) throw new SQLException("Falta el ID generado");
                return rs.getLong(1);
            }
        }
    }
    public List<Registro> listar() throws SQLException {
        List<Registro> registros = new ArrayList<>();
        try (var st = db.createStatement(); var r = st.executeQuery("SELECT * FROM historial ORDER BY id DESC")) {
            while (r.next()) registros.add(new Registro(r.getLong("id"),r.getString("fecha"),
                r.getString("nombre"),r.getInt("bytes_doc"),r.getLong("anterior"),r.getString("plugin"),
                r.getString("motivo"),r.getLong("tiempo"),r.getString("resultado"),r.getString("nota")));
        }
        return registros;
    }
    public boolean anotar(Long id, String nota) throws SQLException {
        try (var st = db.prepareStatement("UPDATE historial SET nota=? WHERE id=?")) {
            st.setString(1,nota);
            st.setLong(2,id);
            return st.executeUpdate()==1;
        }
    }
    public boolean eliminar(Long id) throws SQLException {
        try (var st = db.prepareStatement("DELETE FROM historial WHERE id=?")) {
            st.setLong(1,id);
            return st.executeUpdate()==1;
        }
    }
    public void close() throws SQLException { db.close(); }
}
