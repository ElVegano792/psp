package ej67_cine;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * ESTRENO EN EL CINE
 *
 *  - 25 espectadores. Hay 2 taquillas (30 ms por venta).
 *  - La sala tiene 18 butacas: quien no consigue entrada se va.
 *  - La película empieza cuando todos los que tienen entrada están sentados
 *    y los demás se han ido. Dura 100 ms.
 */
public class Main {
    /** Lanza espectadores y proyeccionista. */
    public static void main(String[] args) throws InterruptedException {
        Cine cine = new Cine(18);
        ExecutorService pool = Executors.newCachedThreadPool();
        pool.execute(new Proyeccionista(cine, 25));
        for (int i = 0; i < 25; i++) {
            pool.execute(new Espectador(cine));
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        System.out.println("Entradas vendidas: " + cine.getVendidas() + " (18)");
    }
}
