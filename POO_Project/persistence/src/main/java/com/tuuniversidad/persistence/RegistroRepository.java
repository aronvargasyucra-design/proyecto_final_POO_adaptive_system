package com.tuuniversidad.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class RegistroRepository {
    // URL de conexión a la base de datos H2 en memoria
    private static final String URL = "jdbc:h2:mem:adaptive_db;DB_CLOSE_DELAY=-1";
    private static final String USER = "sa";
    private static final String PASS = "";

    public RegistroRepository() {
        crearTabla();
    }

    private void crearTabla() {
        String sql = "CREATE TABLE IF NOT EXISTS historial (" +
                     "id INT AUTO_INCREMENT PRIMARY KEY, " +
                     "documento VARCHAR(255), " +
                     "plugin_usado VARCHAR(100), " +
                     "tiempo_ms BIGINT, " +
                     "resultado VARCHAR(255))";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Error creando la tabla: " + e.getMessage());
        }
    }

    public void guardarRegistro(String documento, String plugin, long tiempo, String resultado) {
        String sql = "INSERT INTO historial (documento, plugin_usado, tiempo_ms, resultado) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, documento);
            pstmt.setString(2, plugin);
            pstmt.setLong(3, tiempo);
            pstmt.setString(4, resultado);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al guardar registro: " + e.getMessage());
        }
    }
}