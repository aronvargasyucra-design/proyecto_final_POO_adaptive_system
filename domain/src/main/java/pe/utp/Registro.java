package pe.utp;

/** Traza de una decisión. Solo se edita la nota del usuario. */
public record Registro(long id, String fecha, String nombre, int bytes, long previa,
                       String plugin, String motivo, long tiempo, String resultado, String nota) {}
