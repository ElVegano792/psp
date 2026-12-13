package ej70_peluqueriacanina;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;

/** Recursos de la peluquería. */
public class Local {
    public final Semaphore baneras = new Semaphore(2, true);
    public final Semaphore mesa = new Semaphore(1, true);
    private final List<Integer> terminados = new ArrayList<>();

    /** Apunta un perro terminado. */
    public synchronized void apuntar(int id) {
        terminados.add(id);
    }

    /** Lista de terminados. */
    public synchronized List<Integer> getTerminados() {
        return terminados;
    }
}
