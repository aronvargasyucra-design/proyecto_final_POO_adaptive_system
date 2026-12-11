package com.tuuniversidad.adaptive.core;

import com.tuuniversidad.domain.Documento;
import com.tuuniversidad.plugin.api.DocumentProcessor;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class AdaptiveMonitorTest {

    @Test
    public void testSeleccionaFastProcessorParaDocumentoPequeno() {
        AdaptiveMonitor monitor = new AdaptiveMonitor();
        
        DocumentProcessor fastMock = new DocumentProcessor() {
            public String id() { return "FastProcessor"; }
            public boolean supports(Documento doc) { return true; }
            public String process(Documento doc) { return "Fast"; }
        };
        DocumentProcessor preciseMock = new DocumentProcessor() {
            public String id() { return "PreciseProcessor"; }
            public boolean supports(Documento doc) { return true; }
            public String process(Documento doc) { return "Precise"; }
        };

        List<DocumentProcessor> plugins = Arrays.asList(fastMock, preciseMock);
        Documento docPequeno = new Documento("test.txt", "Texto corto");

        DocumentProcessor elegido = monitor.selectProcessor(docPequeno, plugins);
        assertEquals("FastProcessor", elegido.id(), "Debería elegir FastProcessor para docs pequeños");
    }

    @Test
    public void testSeleccionaPreciseProcessorParaDocumentoGrande() {
        AdaptiveMonitor monitor = new AdaptiveMonitor();
        
        DocumentProcessor fastMock = new DocumentProcessor() {
            public String id() { return "FastProcessor"; }
            public boolean supports(Documento doc) { return true; }
            public String process(Documento doc) { return "Fast"; }
        };
        DocumentProcessor preciseMock = new DocumentProcessor() {
            public String id() { return "PreciseProcessor"; }
            public boolean supports(Documento doc) { return true; }
            public String process(Documento doc) { return "Precise"; }
        };

        List<DocumentProcessor> plugins = Arrays.asList(fastMock, preciseMock);
        
        // Creamos un documento simulado de más de 100KB
        String textoGrande = "A".repeat(200000); 
        Documento docGrande = new Documento("grande.txt", textoGrande);

        DocumentProcessor elegido = monitor.selectProcessor(docGrande, plugins);
        assertEquals("PreciseProcessor", elegido.id(), "Debería elegir PreciseProcessor para docs grandes");
    }
}