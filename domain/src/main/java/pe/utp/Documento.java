package pe.utp;

import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Representa un documento de entrada inmutable.
 * Contiene el nombre y el texto, y calcula métricas como los bytes en UTF-8.
 */
public record Documento(String nombre, String texto) {
    
    /**
     * Constructor del documento.
     * Valida que el nombre y el texto no estén vacíos.
     * 
     * @param nombre El nombre del archivo o identificador del documento.
     * @param texto El contenido completo del documento.
     * @throws IllegalArgumentException Si el nombre o el texto están vacíos o son nulos.
     */
    public Documento {
        if (nombre == null || nombre.isBlank() || texto == null || texto.isBlank())
            throw new IllegalArgumentException("Indique nombre y texto no vacío");
    }

    /**
     * Calcula el tamaño del documento en bytes usando la codificación UTF-8.
     * 
     * @return El número de bytes que ocupa el texto.
     */
    public int bytes() { 
        return texto.getBytes(StandardCharsets.UTF_8).length; 
    }

    /**
     * Cuenta la cantidad de caracteres reales (code points) en el texto.
     * 
     * @return El número de caracteres del documento.
     */
    public int caracteres() { 
        return texto.codePointCount(0, texto.length()); 
    }

    /**
     * Separa el texto en palabras usando espacios en blanco como delimitadores.
     * 
     * @return Una lista de palabras encontradas en el texto.
     */
    public List<String> palabras() {
        return Arrays.asList(texto.strip().split("(?U)\\s+"));
    }
}