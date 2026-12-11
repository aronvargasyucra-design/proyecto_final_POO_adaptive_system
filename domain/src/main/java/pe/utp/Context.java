package pe.utp;

/** Estado previo a la decisión. La última latencia corresponde al documento anterior. */
public record Context(int bytes, long latenciaMs, int limiteBytes, long limiteMs) {
    public boolean grande() { return bytes >= limiteBytes; }
    public boolean lento() { return latenciaMs > limiteMs; }
}
