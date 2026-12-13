package ej76_incendio;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * INCENDIO EN LA SIERRA
 *
 *  - El fuego tiene 1000 puntos de intensidad.
 *  - 3 hidroaviones cargan en el pantano (solo cabe 1 a la vez, 40 ms) y descargan (-50).
 *  - 4 brigadas atacan a pie (-10 cada 30 ms).
 *  - Se termina cuando el fuego llega a 0 o a los 3 segundos.
 */
public class Main {
    /** Lanza los medios y muestra el parte. */
    public static void main(String[] args) throws InterruptedException {
        Fuego fuego = new Fuego(1000);
        Semaphore pantano = new Semaphore(1, true);
        ExecutorService pool = Executors.newFixedThreadPool(7);
        for (int i = 0; i < 3; i++) {
            pool.execute(new Hidroavion(fuego, pantano));
        }
        for (int i = 0; i < 4; i++) {
            pool.execute(new Brigada(fuego));
        }
        pool.shutdown();
        if (!pool.awaitTermination(3, TimeUnit.SECONDS)) {
            pool.shutdownNow();
        }
        System.out.println("Intensidad final: " + fuego.getIntensidad());
    }
}
