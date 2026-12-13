package ej67_cine;

import java.util.concurrent.Semaphore;

/** Semáforos para taquillas, butacas y señales. */
public class Cine {
    private final Semaphore taquillas = new Semaphore(2, true);
    private final Semaphore butacas;
    public final Semaphore listos = new Semaphore(0);
    public final Semaphore fin = new Semaphore(0);
    private int vendidas = 0;

    /** Recibe el número de butacas. */
    public Cine(int aforo) {
        butacas = new Semaphore(aforo);
    }

    /** Pasa por taquilla; false si ya no quedan butacas. */
    public boolean comprar() throws InterruptedException {
        taquillas.acquire();
        Thread.sleep(30);
        boolean hay = butacas.tryAcquire();
        if (hay) {
            synchronized (this) {
                vendidas++;
            }
        }
        taquillas.release();
        return hay;
    }

    /** Entradas vendidas. */
    public synchronized int getVendidas() {
        return vendidas;
    }
}
