package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ENUNCIADO
 *
 * Un gimnasio tiene 3 bancos y 10 discos. 12 deportistas hacen 4 series cada uno. Para una
 * serie necesitan un banco y 2, 4 o 6 discos (según el deportista), que cogen todos a la
 * vez. Indica las series totales.
 *
 * CLAVES: pedir varios permisos de golpe con acquire(n), siempre en el mismo orden.
 */
public class Ej33_Gimnasio {

    /** Material compartido. */
    static class Gimnasio {
        final Semaphore bancos = new Semaphore(3, true);
        final Semaphore discos = new Semaphore(10, true);
        final AtomicInteger series = new AtomicInteger();
    }

    /** HILO: un deportista. */
    static class Deportista implements Runnable {
        private final Gimnasio gym;
        private final int discos;

        /** Recibe el gimnasio y cuántos discos usa. */
        Deportista(Gimnasio gym, int discos) {
            this.gym = gym;
            this.discos = discos;
        }

        /** Hace 4 series. */
        @Override
        public void run() {
            try {
                for (int i = 0; i < 4; i++) {
                    dormir(10, 40);
                    hacerSerie();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        /** Coge banco y discos, entrena y devuelve. */
        private void hacerSerie() throws InterruptedException {
            gym.bancos.acquire();
            gym.discos.acquire(discos);
            dormir(20, 50);
            gym.series.incrementAndGet();
            gym.discos.release(discos);
            gym.bancos.release();
        }
    }

    /** Lanza el gimnasio. */
    public static void main(String[] args) throws InterruptedException {
        Gimnasio gym = new Gimnasio();
        List<Runnable> tareas = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            tareas.add(new Deportista(gym, 2 + 2 * (i % 3)));
        }
        ejecutar(tareas);
        System.out.println("Series: " + gym.series + " (esperado 48)");
    }

    /** Duerme el hilo actual un tiempo aleatorio entre min y max milisegundos. */
    private static void dormir(int min, int max) throws InterruptedException {
        Thread.sleep(ThreadLocalRandom.current().nextInt(min, max + 1));
    }

    /** Lanza cada tarea en un hilo del pool y espera a que terminen todas. */
    private static void ejecutar(List<Runnable> tareas) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(tareas.size());
        tareas.forEach(pool::execute);
        pool.shutdown(); // no admite más tareas, pero deja acabar las lanzadas
        if (!pool.awaitTermination(1, TimeUnit.MINUTES)) {
            pool.shutdownNow();
            System.out.println("AVISO: algún hilo se ha quedado bloqueado");
        }
    }
}
