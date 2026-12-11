package pe.utp;

/** Plantilla común de los dos algoritmos Java. */
public abstract class BaseProcessor implements DocumentProcessor {
    protected abstract String detalle(Documento doc);
    @Override public final Result<Analisis> execute(Documento doc) {
        return new Result<>(new Analisis(doc.caracteres(), doc.palabras().size(), detalle(doc)));
    }
}
