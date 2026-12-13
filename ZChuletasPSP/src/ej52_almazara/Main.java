package ej52_almazara;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * LA ALMAZARA DE JAÉN
 *
 * Llega la campaña de la aceituna y hay que organizar la cooperativa.
 *
 *  - 4 jornaleros hacen 8 viajes cada uno, con 50 a 100 kilos por viaje.
 *  - Dejan la aceituna en una tolva donde caben 300 kilos. Si no cabe, esperan.
 *  - La prensa necesita 100 kilos para cada prensada (60 ms) y saca 20 litros.
 *  - Cuando no lleguen más viajes y queden menos de 100 kilos, la prensa para.
 *  - Queremos saber los kilos recogidos, los litros obtenidos y lo que sobra.
 *
 * ESTILO: bloques synchronized(cerrojo) en vez de métodos synchronized,
 * y el hilo productor escrito como lambda.
 */
public class Main {

    /** Lanza la prensa y los jornaleros y muestra el balance. */
    public static void main(String[] args) throws InterruptedException {
        Tolva tolva = new Tolva(300, 4);
        Prensa prensa = new Prensa(tolva);
        ExecutorService pool = Executors.newFixedThreadPool(5);
        pool.execute(prensa);
        for (int i = 0; i < 4; i++) {
            pool.execute(() -> recoger(tolva)); // una lambda también es un Runnable
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        System.out.println("Recogidos: " + tolva.getRecogidos() + " kg");
        System.out.println("Aceite: " + prensa.getLitros() + " litros");
        System.out.println("Sobran: " + tolva.getKilos() + " kg");
    }

    /** Trabajo de un jornalero: 8 viajes. */
    private static void recoger(Tolva tolva) {
        try {
            for (int i = 0; i < 8; i++) {
                Thread.sleep(20 + (int) (Math.random() * 40));
                tolva.volcar(50 + (int) (Math.random() * 51));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            tolva.jornaleroTermina();
        }
    }
}
