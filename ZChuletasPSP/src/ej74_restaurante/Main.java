package ej74_restaurante;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * MENÚ DEL DÍA
 *
 *  - El restaurante tiene 3 mesas. Llegan 9 comensales.
 *  - Sentado, el comensal pide y espera su plato; 1 cocinero cocina en orden (30 ms).
 *  - Cuando le sirven, come (50 ms) y deja la mesa.
 */
public class Main {
    /** Abre el restaurante. */
    public static void main(String[] args) throws InterruptedException {
        Sala sala = new Sala(3);
        Thread cocinero = new Thread(new Cocinero(sala));
        cocinero.start();
        ExecutorService pool = Executors.newCachedThreadPool();
        for (int i = 1; i <= 9; i++) {
            pool.execute(new Comensal(i, sala));
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        cocinero.interrupt(); // ya no hay clientes
        cocinero.join();
        System.out.println("Todos han comido");
    }
}
