package ej60_carniceria;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * LA CARNICERÍA DEL MERCADO
 *
 *  - 12 clientes cogen número al entrar.
 *  - 1 carnicero atiende estrictamente por orden de número (20 a 40 ms).
 * Resuélvelo con un semáforo por número, sin wait ni notify.
 */
public class Main {
    /** Lanza el carnicero y los clientes. */
    public static void main(String[] args) throws InterruptedException {
        Turnero turnero = new Turnero(12);
        ExecutorService pool = Executors.newCachedThreadPool();
        pool.execute(new Carnicero(turnero, 12));
        for (int i = 1; i <= 12; i++) {
            pool.execute(new Cliente(turnero, i));
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        System.out.println("Cerrado");
    }
}
