package pe.utp;

import java.sql.SQLException;
import java.util.List;

/** Operaciones sobre una bitácora con identificadores numéricos. */
public interface Repository<T, K extends Number> {
    K guardar(T item) throws SQLException;
    List<T> listar() throws SQLException;
    boolean anotar(K id, String nota) throws SQLException;
    boolean eliminar(K id) throws SQLException;
}
