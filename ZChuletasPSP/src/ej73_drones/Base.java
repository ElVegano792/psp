package ej73_drones;

import java.util.concurrent.Semaphore;

/** Almacén de paquetes y cargadores. */
public class Base {
    private int paquetes;
    private int recargas = 0;
    private final Semaphore cargadores;

    /** Recibe paquetes y número de cargadores. */
    public Base(int paquetes, int numeroCargadores) {
        this.paquetes = paquetes;
        cargadores = new Semaphore(numeroCargadores, true);
    }

    /** Coge un paquete; false si no quedan. */
    public synchronized boolean cogerPaquete() {
        if (paquetes == 0) {
            return false;
        }
        paquetes--;
        return true;
    }

    /** Recarga la batería. El sleep va fuera de synchronized. */
    public void recargar() throws InterruptedException {
        cargadores.acquire();
        Thread.sleep(60);
        synchronized (this) {
            recargas++;
        }
        cargadores.release();
    }

    /** Recargas totales. */
    public synchronized int getRecargas() {
        return recargas;
    }
}
