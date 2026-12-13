package ej63_autosdechoque;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * LOS COCHES DE CHOQUE
 *
 *  - La pista tiene 5 coches. Hay 20 niños.
 *  - Una tanda solo empieza cuando hay 5 niños montados. Dura 100 ms.
 *  - No sube nadie de la siguiente tanda hasta que han bajado los 5.
 * Solo semáforos, sin un hilo que dirija: el último en subir y el último en bajar avisan.
 */
public class Main {
    /** Lanza los niños. */
    public static void main(String[] args) throws InterruptedException {
        Pista pista = new Pista(5);
        ExecutorService pool = Executors.newFixedThreadPool(20);
        for (int i = 0; i < 20; i++) {
            pool.execute(new Nino(pista));
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        System.out.println("Tandas: " + pista.getTandas() + " (esperado 4)");
    }
}
