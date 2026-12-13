package apuntes4_productorconsumidor;

import java.util.ArrayDeque;
import java.util.Queue;

/** Almacén genérico con monitor. */
public class AlmacenMonitor {
    private final Queue<String> cola = new ArrayDeque<>(); // add() mete, poll() saca el primero
    private final int capacidad;
    private int productores; // cuántos siguen produciendo
    private int sacadas = 0;

    /** Capacidad y número de productores. */
    public AlmacenMonitor(int capacidad, int productores) {
        this.capacidad = capacidad;
        this.productores = productores;
    }

    /** Mete un elemento; espera si está lleno. */
    public synchronized void meter(String cosa) throws InterruptedException {
        while (cola.size() == capacidad) {
            wait();
        }
        cola.add(cosa);
        notifyAll(); // puede haber consumidores dormidos porque estaba vacío
    }

    /** Saca un elemento; devuelve null si ya no habrá más. */
    public synchronized String sacar() throws InterruptedException {
        while (cola.isEmpty() && productores > 0) { // vacío PERO aún puede llegar algo
            wait();
        }
        String cosa = cola.poll(); // null si está vacía
        if (cosa != null) {
            sacadas++;
            notifyAll();           // hay un hueco para un productor
        }
        return cosa;
    }

    /** Un productor avisa de que ha acabado. */
    public synchronized void productorTermina() {
        productores--;
        notifyAll(); // para que los consumidores dormidos vuelvan a mirar
    }

    /** Total consumido. */
    public synchronized int getSacadas() {
        return sacadas;
    }
}
