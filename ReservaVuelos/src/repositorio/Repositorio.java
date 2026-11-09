package repositorio;

import java.util.List;

public interface Repositorio<T> extends Iterable<T> {

    void agregar(T elemento);

    boolean eliminar(T elemento);

    List<T> listar();
}
