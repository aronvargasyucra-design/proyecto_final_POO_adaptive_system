package com.tuuniversidad.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Clase encargada de la persistencia de datos mediante JDBC.
 * Utiliza una base de datos H2 en memoria para guardar el historial de procesamientos.
 * 
 * @author Aron Vargas (y equipo)
 * @version 1.0
 */
public class RegistroRepository {
    
    /** URL de conexión a la base de datos H2 en memoria. */
    private static final String URL = "jdbc:h2:mem:adaptive_db;DB_CLOSE_DELAY=-1";
    
    /** Usuario por defecto de la base de datos H2. */
    private static final String USER = "sa";
    
    /** Contraseña por defecto (vacía) para la base de datos H2. */
    private static final String PASS = "";

    /**
     * Constructor que inicializa la base de datos y crea la tabla si no existe.
     */
    public RegistroRepository() {
        crearTabla();
    }

    /**
     * Crea la tabla de historial en la base de datos si aún no ha sido creada.
     * La tabla almacena el documento, el plugin usado, el tiempo y el resultado.
     */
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

    /**
     * Guarda un registro del procesamiento en la base de datos.
     * 
     * @param documento Nombre del documento que fue procesado.
     * @param plugin Nombre del plugin (FastProcessor, SafeProcessor, etc.) que realizó el procesamiento.
     * @param tiempo Tiempo de ejecución del procesamiento en milisegundos.
     * @param resultado Texto con el resultado obtenido por el plugin.
     */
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
