package pe.utp;

import java.util.*;

/** Carga únicamente procesadores de la aplicación desde su configuración local de confianza. */
public final class PluginManager {
    private final Map<String,DocumentProcessor> plugins = new LinkedHashMap<>();

    public PluginManager(List<String> nombres) {
        for (String nombre : nombres) {
            if (!nombre.startsWith("pe.utp.")) throw new IllegalArgumentException("Paquete no permitido");
            try {
                var tipo = Class.forName(nombre, false, getClass().getClassLoader())
                    .asSubclass(DocumentProcessor.class);
                var p = tipo.getConstructor().newInstance();
                if (plugins.putIfAbsent(p.id(),p) != null)
                    throw new IllegalArgumentException("ID repetido " + p.id());
            } catch (ReflectiveOperationException | ClassCastException e) {
                throw new IllegalArgumentException("Plugin inválido " + nombre, e);
            }
        }
    }
    public DocumentProcessor obtener(String id, Context c) {
        var p = plugins.get(id);
        if (p == null || !p.supports(c)) throw new IllegalStateException("Plugin no disponible " + id);
        return p;
    }
    public Set<String> disponibles() { return Set.copyOf(plugins.keySet()); }
}
