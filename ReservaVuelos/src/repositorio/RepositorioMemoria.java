package repositorio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import utilidades.Validador;

public class RepositorioMemoria<T> implements Repositorio<T> {

    private final ArrayList<T> elementos = new ArrayList<>();

    @Override
    public void agregar(T elemento) {
        Validador.validarObjetoObligatorio(elemento, "Elemento");
        elementos.add(elemento);
    }

    @Override
    public boolean eliminar(T elemento) {
        return elementos.remove(elemento);
    }

    @Override
    public List<T> listar() {
        return Collections.unmodifiableList(elementos);
    }

    @Override
    public Iterator<T> iterator() {
        return Collections.unmodifiableList(elementos).iterator();
    }
}