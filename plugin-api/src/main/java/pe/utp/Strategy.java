package pe.utp;

/** Contrato independiente del lenguaje de implementación. */
public interface Strategy<I,O> {
    String id();
    boolean supports(Context c);
    Result<O> execute(I input);
}
