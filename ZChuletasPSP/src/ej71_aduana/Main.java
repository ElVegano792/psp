package ej71_aduana;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * LA ADUANA DEL PUERTO
 *
 *  - Hay 2 inspectores. Llegan 10 camiones normales y 4 con mercancía perecedera.
 *  - Inspeccionar lleva 50 ms.
 *  - Un camión normal no puede empezar mientras haya uno perecedero esperando.
 * Solo semáforos, sin wait ni notify.
 */
public class Main {
    /** Lanza los camiones. */
    public static void main(String[] args) throws InterruptedException {
        Aduana aduana = new Aduana(2);
        ExecutorService pool = Executors.newCachedThreadPool();
        for (int i = 1; i <= 14; i++) {
            pool.execute(new Camion(i, i > 10, aduana));
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        System.out.println("Inspeccionados: " + aduana.getTotal() + " (14)");
    }
}
