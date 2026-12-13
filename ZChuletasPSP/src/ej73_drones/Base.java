package ej73_drones;

import java.util.concurrent.Semaphore;

/** Almacén de paquetes y cargadores. */
public class Base {
    private int paquetes;                // los que quedan por repartir
    private int recargas = 0;            // contador de recargas hechas
    private final Semaphore cargadores;  // tantos permisos como cargadores

    /** Recibe paquetes y número de cargadores. */
    public Base(int paquetes, int numeroCargadores) {
        this.paquetes = paquetes;
        cargadores = new Semaphore(numeroCargadores, true);
    }

    /** Coge un paquete; false si no quedan. */
    public synchronized boolean cogerPaquete() {
        // synchronized: mirar si queda y restar tienen que hacerse "de golpe".
        // Si no, dos drones podrían coger el mismo último paquete.
        if (paquetes == 0) {
            return false; // no queda nada: el dron terminará
        }
        paquetes--;
        return true;
    }

    /** Recarga la batería. */
    public void recargar() throws InterruptedException {
        cargadores.acquire();  // cojo un cargador; si los 2 están ocupados, espero
        Thread.sleep(60);      // cargando (FUERA de synchronized para que carguen 2 a la vez)
        synchronized (this) {
            recargas++;        // dos drones pueden llegar aquí a la vez: hay que proteger
        }
        cargadores.release();  // dejo el cargador libre para otro
    }

    /** Recargas totales. */
    public synchronized int getRecargas() {
        return recargas;
    }
}
