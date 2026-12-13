package apuntes4_productorconsumidor;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.Semaphore;

/** Almacén genérico con 3 semáforos: el esquema clásico. */
public class AlmacenSemaforos {
    private final Queue<String> cola = new ArrayDeque<>();
    private final Semaphore huecos;                        // sitios libres
    private final Semaphore elementos = new Semaphore(0);  // cosas que hay
    private final Semaphore mutex = new Semaphore(1);      // protege la cola

    /** Al empezar todo son huecos. */
    public AlmacenSemaforos(int capacidad) {
        huecos = new Semaphore(capacidad);
    }

    /** Orden obligatorio: primero hueco, luego mutex (al revés = interbloqueo). */
    public void meter(String cosa) throws InterruptedException {
        huecos.acquire();     // 1) reservo sitio
        mutex.acquire();      // 2) entro en la cola
        cola.add(cosa);
        mutex.release();
        elementos.release();  // 3) aviso: hay una cosa más
    }

    /** El proceso simétrico. */
    public String sacar() throws InterruptedException {
        elementos.acquire();  // 1) espero a que haya algo
        mutex.acquire();
        String cosa = cola.poll();
        mutex.release();
        huecos.release();     // 2) aviso: hay un hueco más
        return cosa;
    }
}
