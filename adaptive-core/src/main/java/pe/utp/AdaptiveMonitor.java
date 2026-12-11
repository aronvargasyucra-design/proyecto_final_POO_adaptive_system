package pe.utp;

import java.util.*;
import java.util.function.*;
import java.time.Instant;

/** Monitor de una sesión. Evalúa las reglas en orden y conserva la última latencia. */
public final class AdaptiveMonitor {
    private record Regla(Predicate<Context> aplica, String id, String motivo) {}
    private final List<Regla> reglas = List.of(
        new Regla(Context::grande,"Precise","Tamaño igual o superior al límite"),
        new Regla(Context::lento,"Safe","Latencia anterior superior al límite"),
        new Regla(c -> true,"Fast","Tamaño y latencia normales"));
    private final PluginManager gestor;
    private final int bytes;
    private final long ms;
    private final LongSupplier reloj;
    private long anterior;

    public AdaptiveMonitor(PluginManager gestor, int bytes, long ms) {
        this(gestor, bytes, ms, System::nanoTime);
    }
    /** Permite reproducir una demora sin dormir el hilo ni falsear mediciones reales. */
    public AdaptiveMonitor(PluginManager gestor, int bytes, long ms, LongSupplier reloj) {
        if (bytes <= 0 || ms <= 0) throw new IllegalArgumentException("Umbrales positivos requeridos");
        this.gestor = gestor;
        this.bytes = bytes;
        this.ms = ms;
        this.reloj = reloj;
    }
    public Registro procesar(Documento d) {
        Context c = new Context(d.bytes(), anterior, bytes, ms);
        Regla r = reglas.stream().filter(x -> x.aplica().test(c)).findFirst().orElseThrow();
        DocumentProcessor p = gestor.obtener(r.id(), c);
        long inicio = reloj.getAsLong();
        Analisis a = p.execute(d).valor();
        anterior = (reloj.getAsLong() - inicio) / 1_000_000;
        String salida = "Caracteres = " + a.caracteres() + ", palabras = " + a.palabras() + ". " + a.detalle();
        return new Registro(0, Instant.now().toString(), d.nombre(), c.bytes(), c.latenciaMs(),
                            p.id(), r.motivo(), anterior, salida, "");
    }
}
