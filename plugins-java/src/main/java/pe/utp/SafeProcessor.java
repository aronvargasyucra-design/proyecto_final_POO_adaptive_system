package pe.utp;

/** Tras una demora se limita el análisis adicional a revisar controles de texto. */
public final class SafeProcessor extends BaseProcessor {
    public String id() { return "Safe"; }
    public boolean supports(Context c) { return true; }
    protected String detalle(Documento doc) {
        long controles = doc.texto().codePoints()
            .filter(c -> Character.isISOControl(c) && !Character.isWhitespace(c)).count();
        return "Controles inesperados = " + controles;
    }
}
