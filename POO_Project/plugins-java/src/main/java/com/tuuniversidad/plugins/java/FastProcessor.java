package com.tuuniversidad.plugins.java;

import com.tuuniversidad.plugin.api.DocumentProcessor;
import com.tuuniversidad.domain.Documento;

public class FastProcessor implements DocumentProcessor {
    @Override
    public String id() { return "FastProcessor"; }

    @Override
    public boolean supports(Documento doc) {
        return doc.getTamanoKB() < 100; // Soporta docs menores a 100KB
    }

    @Override
    public String process(Documento doc) {
        // Lógica rápida: solo cuenta caracteres
        return "Procesado rápido: " + doc.getContenido().length() + " caracteres.";
    }
}