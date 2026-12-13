package ej59_vendimia;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * LA VENDIMIA
 *
 *  - 5 vendimiadores llenan cestos (30 a 80 ms) y los dejan en el remolque (caben 6).
 *  - 2 pisadores cogen cestos y tardan 90 ms en pisar cada uno.
 *  - A los 2 segundos se pone a llover y TODO el mundo para de inmediato.
 *  - Queremos los cestos recogidos, los pisados y los que quedan en el remolque.
 */
public class Main {
    /** Organiza la jornada y la corta a los 2 segundos. */
    public static void main(String[] args) throws InterruptedException {
        Remolque remolque = new Remolque();
        ExecutorService pool = Executors.newFixedThreadPool(7);
        for (int i = 0; i < 5; i++) {
            pool.execute(new Vendimiador(remolque));
        }
        for (int i = 0; i < 2; i++) {
            pool.execute(new Pisador(remolque));
        }
        Thread.sleep(2000);
        System.out.println("¡Llueve!");
        pool.shutdownNow(); // interrumpe sleep() y wait()
        pool.awaitTermination(5, TimeUnit.SECONDS);
        remolque.informe();
    }
}
