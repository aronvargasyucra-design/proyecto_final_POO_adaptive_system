package pe.utp;

import java.util.Objects;
/** Resultado tipado de una estrategia. */
public record Result<O>(O valor) {
    public Result { Objects.requireNonNull(valor); }
}
