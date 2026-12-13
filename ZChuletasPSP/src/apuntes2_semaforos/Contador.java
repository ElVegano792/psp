package apuntes2_semaforos;

import java.util.concurrent.Semaphore;

/** Variable compartida protegida con un semáforo de 1 permiso. */
public class Contador {
    private final Semaphore mutex = new Semaphore(1); // "mutex" = exclusión mutua
    private int valor = 0;

    /** valor++ son tres pasos (leer, sumar, guardar): sin proteger se pierden sumas. */
    public void sumar() throws InterruptedException {
        mutex.acquire();   // entro yo solo
        valor++;           // SECCIÓN CRÍTICA
        mutex.release();   // salgo
    }

    /** Se lee cuando ya han terminado todos. */
    public int getValor() {
        return valor;
    }
}
