package ej77_escaperoom;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * ESCAPE ROOM
 *
 *  - Llegan 15 jugadores. Juegan en grupos de 5 y solo hay 1 sala.
 *  - Un grupo entra cuando están los 5 y la sala está libre; juega 100 ms.
 *  - Nadie del grupo siguiente entra hasta que la sala queda vacía.
 */
public class Main {
    /** Lanza los jugadores. */
    public static void main(String[] args) throws InterruptedException {
        Sala sala = new Sala();
        ExecutorService pool = Executors.newCachedThreadPool();
        for (int i = 0; i < 15; i++) {
            pool.execute(new Jugador(sala));
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        System.out.println("Partidas: " + sala.getPartidas() + " (esperado 3)");
    }
}
