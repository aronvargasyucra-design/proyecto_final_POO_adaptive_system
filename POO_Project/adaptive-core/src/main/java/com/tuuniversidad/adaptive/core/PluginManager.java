package com.tuuniversidad.adaptive.core;

import com.tuuniversidad.plugin.api.DocumentProcessor;
import java.util.ArrayList;
import java.util.List;

public class PluginManager {
    public List<DocumentProcessor> cargarPlugins(List<String> nombresClases) {
        List<DocumentProcessor> pluginsCargados = new ArrayList<>();
        for (String nombreClase : nombresClases) {
            try {
                Class<?> clazz = Class.forName(nombreClase);
                if (DocumentProcessor.class.isAssignableFrom(clazz)) {
                    DocumentProcessor plugin = (DocumentProcessor) clazz.getDeclaredConstructor().newInstance();
                    pluginsCargados.add(plugin);
                    System.out.println("Plugin cargado dinámicamente: " + plugin.id());
                }
            } catch (Exception e) {
                System.err.println("Error al cargar el plugin " + nombreClase + ": " + e.getMessage());
            }
        }
        return pluginsCargados;
    }
}