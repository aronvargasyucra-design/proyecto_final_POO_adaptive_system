package pe.utp;

/** Evita pasos de análisis adicionales en documentos pequeños. */
public final class FastProcessor extends BaseProcessor {
    public String id() { return "Fast"; }
    public boolean supports(Context c) { return !c.grande() && !c.lento(); }
    protected String detalle(Documento doc) { return "Conteo básico"; }
}
