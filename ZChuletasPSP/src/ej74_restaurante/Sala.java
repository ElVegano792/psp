package ej74_restaurante;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.Semaphore;

/** Mesas y cola de comandas. */
public class Sala {
    public final Semaphore mesas;
    private final Semaphore pedidos = new Semaphore(0);
    private final Queue<Comanda> cola = new ArrayDeque<>();

    /** Recibe el número de mesas. */
    public Sala(int numeroMesas) {
        mesas = new Semaphore(numeroMesas, true);
    }

    /** Apunta una comanda. */
    public void pedir(Comanda c) {
        synchronized (cola) {
            cola.add(c);
        }
        pedidos.release();
    }

    /** El cocinero espera la siguiente comanda. */
    public Comanda siguiente() throws InterruptedException {
        pedidos.acquire();
        synchronized (cola) {
            return cola.remove();
        }
    }
}
