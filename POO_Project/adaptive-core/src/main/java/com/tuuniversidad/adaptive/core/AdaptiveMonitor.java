
package com.tuuniversidad.adaptive.core;

import com.tuuniversidad.domain.Documento;
import com.tuuniversidad.plugin.api.DocumentProcessor;
import java.util.ArrayList;
import java.util.List;

public class AdaptiveMonitor {
    private long latenciaMedia = 0;
    private List<Long> historialTiempos = new ArrayList<>();

    public DocumentProcessor selectProcessor(Documento doc, List<DocumentProcessor> plugins) {
        // Regla 1: Si es muy grande, usar PreciseProcessor (Scala)
        if (doc.getTamanoKB() >= 100) {
            return findPlugin("PreciseProcessor", plugins);
        }
        // Regla 2: Si la latencia es alta (rendimiento bajo), usar SafeProcessor
        if (latenciaMedia > 500) { // 500 ms
            return findPlugin("SafeProcessor", plugins);
        }
        // Por defecto: FastProcessor
        return findPlugin("FastProcessor", plugins);
    }

    public void registrarTiempo(long tiempoMs) {
        historialTiempos.add(tiempoMs);
        latenciaMedia = (long) historialTiempos.stream().mapToLong(Long::longValue).average().orElse(0);
    }

    private DocumentProcessor findPlugin(String id, List<DocumentProcessor> plugins) {
        return plugins.stream()
                .filter(p -> p.id().equals(id))
                .findFirst()
                .orElse(null);
    }
}