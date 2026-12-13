package ej70_peluqueriacanina;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * PELUQUERÍA CANINA
 *
 *  - 2 bañeras y 1 mesa de corte. 10 perros.
 *  - Cada perro primero se baña (40 ms) y luego se le corta el pelo (30 ms).
 *  - Un perro mojado no puede quedarse fuera: no deja la bañera hasta que la mesa esté libre.
 *  - Queremos el orden en que terminan.
 */
public class Main {
    /** Lanza los perros. */
    public static void main(String[] args) throws InterruptedException {
        Local local = new Local();
        ExecutorService pool = Executors.newCachedThreadPool();
        for (int i = 1; i <= 10; i++) {
            pool.execute(new Perro(i, local));
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        System.out.println("Terminan: " + local.getTerminados());
    }
}
