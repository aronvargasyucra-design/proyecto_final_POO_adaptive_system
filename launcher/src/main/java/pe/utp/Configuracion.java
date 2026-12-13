package pe.utp;

import com.google.gson.Gson;
import java.util.*;
import java.io.*;
import java.nio.file.*;

/** Configuración de la aplicación al iniciar. */
public record Configuracion(int limiteBytes, long limiteMs, String url, List<String> plugins) {
    public Configuracion {
        if (limiteBytes < 2 || limiteBytes > 10000000 || limiteMs < 1 || limiteMs > 60000
            || url == null || !url.matches("jdbc:h2:file:[a-zA-Z0-9_./-]+"))
            throw new IllegalArgumentException("Revise los umbrales o la ruta H2");
        plugins = List.copyOf(plugins);
    }
       public static Configuracion leer(Path p) throws IOException {
        try {
            var conf = new Gson().fromJson(Files.readString(p), Configuracion.class);
            if (conf == null) {
                throw new IllegalArgumentException("El archivo config.json está vacío o mal formado.");
            }
            return conf;
        } catch (Exception e) {
            throw new IOException("Error crítico leyendo config.json: " + e.getMessage());
        }
    }
}
