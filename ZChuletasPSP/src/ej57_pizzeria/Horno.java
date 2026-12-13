package ej57_pizzeria;

import java.util.concurrent.Semaphore;

/** Recurso compartido: dos semáforos bastan porque solo se cuentan pizzas. */
public class Horno {
    private final Semaphore libres;
    private final Semaphore dentro = new Semaphore(0);

    /** Recibe la capacidad. */
    public Horno(int capacidad) {
        libres = new Semaphore(capacidad);
    }

    /** Mete una pizza. */
    public void meter() throws InterruptedException {
        libres.acquire();
        dentro.release();
    }

    /** Saca una pizza. */
    public void sacar() throws InterruptedException {
        dentro.acquire();
        libres.release();
    }
}
