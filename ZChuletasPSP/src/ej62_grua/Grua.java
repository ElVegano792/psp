package ej62_grua;

import java.util.concurrent.Semaphore;

/** La grúa: exclusión mutua justa. */
public class Grua {
    private final Semaphore libre = new Semaphore(1, true);
    private int usos = 0;

    /** Usa la grúa durante 30 ms. */
    public void usar(String tarea) throws InterruptedException {
        libre.acquire();
        try {
            usos++;
            System.out.println(tarea);
            Thread.sleep(30);
        } finally {
            libre.release();
        }
    }

    /** Usos totales. */
    public int getUsos() {
        return usos;
    }
}
