package ej56_itv;

import java.util.ArrayDeque;
import java.util.Queue;

/** Monitor: la cola de la ITV. */
public class Estacion {
    private final Queue<Coche> cola = new ArrayDeque<>();
    private boolean cerrada = false;

    /** El coche se pone en la cola y espera su resultado. */
    public synchronized void pasar(Coche coche) throws InterruptedException {
        cola.add(coche);
        notifyAll();
        while (!coche.revisado()) {
            wait();
        }
    }

    /** El inspector coge el siguiente coche, o null al cerrar. */
    public synchronized Coche siguiente() throws InterruptedException {
        while (cola.isEmpty() && !cerrada) {
            wait();
        }
        return cola.poll();
    }

    /** Anota el resultado y avisa al dueño. */
    public synchronized void resultado(Coche coche, boolean apto) {
        coche.anotar(apto);
        notifyAll();
    }

    /** No vendrán más coches. */
    public synchronized void cerrar() {
        cerrada = true;
        notifyAll();
    }
}
