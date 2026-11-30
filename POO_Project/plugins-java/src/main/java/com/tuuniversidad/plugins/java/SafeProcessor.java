package com.tuuniversidad.plugins.java;

import com.tuuniversidad.plugin.api.DocumentProcessor;
import com.tuuniversidad.domain.Documento;

public class SafeProcessor implements DocumentProcessor {
    @Override
    public String id() { return "SafeProcessor"; }

    @Override
    public boolean supports(Documento doc) {
        return true; // Soporta cualquier documento (es el plan B)
    }

    @Override
    public String process(Documento doc) {
        // Lógica segura: valida que el documento no esté vacío
        if (doc.getContenido() == null || doc.getContenido().isEmpty()) {
            return "Error: El documento está vacío.";
        }
        return "Procesado seguro: Documento válido.";
    }
}