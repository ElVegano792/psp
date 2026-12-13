package ej76_incendio;

import java.util.concurrent.Semaphore;

/** Hilo de un hidroavión. */
public class Hidroavion implements Runnable {
    private final Fuego fuego;
    private final Semaphore pantano;

    /** Recibe el fuego y el pantano. */
    public Hidroavion(Fuego fuego, Semaphore pantano) {
        this.fuego = fuego;
        this.pantano = pantano;
    }

    /** Carga y descarga mientras haya fuego. */
    @Override
    public void run() {
        try {
            while (fuego.activo()) {
                pantano.acquire();
                try {
                    Thread.sleep(40);
                } finally {
                    pantano.release();
                }
                Thread.sleep(60);
                fuego.atacar(50);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
