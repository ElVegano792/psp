package ej63_autosdechoque;

import java.util.concurrent.Semaphore;

/** Barrera de entrada y de salida hecha con semáforos. */
public class Pista {
    private final int plazas;
    private final Semaphore puerta;
    private final Semaphore arranque = new Semaphore(0);
    private int montados = 0;
    private int tandas = 0;

    /** Recibe el número de coches. */
    public Pista(int plazas) {
        this.plazas = plazas;
        puerta = new Semaphore(plazas);
    }

    /** Sube y espera a que la pista esté llena. */
    public void subir() throws InterruptedException {
        puerta.acquire();
        synchronized (this) {
            if (++montados == plazas) {
                tandas++;
                System.out.println("Arranca la tanda " + tandas);
                arranque.release(plazas);
            }
        }
        arranque.acquire();
    }

    /** Baja; el último abre la puerta a la siguiente tanda. */
    public void bajar() {
        synchronized (this) {
            if (--montados == 0) {
                puerta.release(plazas);
            }
        }
    }

    /** Tandas realizadas. */
    public synchronized int getTandas() {
        return tandas;
    }
}
