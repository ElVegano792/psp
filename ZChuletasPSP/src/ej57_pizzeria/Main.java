package ej57_pizzeria;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * PIZZERÍA LA NONNA
 *
 *  - 2 pizzeros preparan 10 pizzas cada uno (20 a 50 ms).
 *  - En el horno caben 4 pizzas; si está lleno, el pizzero espera.
 *  - 1 hornero tarda 30 ms en sacar y cortar cada pizza.
 *  - El hornero se va cuando ha sacado las 20.
 * Hazlo con semáforos.
 */
public class Main {
    /** Prepara el horno y los trabajadores. */
    public static void main(String[] args) throws InterruptedException {
        Horno horno = new Horno(4);
        Hornero hornero = new Hornero(horno, 20);
        ExecutorService pool = Executors.newFixedThreadPool(3);
        pool.execute(new Pizzero(horno, 10));
        pool.execute(new Pizzero(horno, 10));
        pool.execute(hornero);
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        System.out.println("Pizzas sacadas: " + hornero.getSacadas() + " (esperado 20)");
    }
}
