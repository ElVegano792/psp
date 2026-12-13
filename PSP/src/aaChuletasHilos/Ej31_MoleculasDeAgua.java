package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Hay 20 hilos hidrógeno y 10 hilos oxígeno. Para formar una molécula de agua deben
 * juntarse exactamente 2 hidrógenos y 1 oxígeno; ninguno continúa hasta que la molécula
 * está formada. Indica las moléculas creadas.
 *
 * CLAVES: formar grupos de composición exacta con semáforos; el oxígeno dirige.
 */
public class Ej31_MoleculasDeAgua {

    /** Semáforos compartidos. */
    static class Reactor {
        final Semaphore turnoOxigeno = new Semaphore(1); // una molécula a la vez
        final Semaphore llegaH = new Semaphore(0);
        final Semaphore pasaH = new Semaphore(0);
        final Semaphore hechoH = new Semaphore(0);
        int moleculas = 0;
    }

    /** HILO: un hidrógeno. */
    static class Hidrogeno implements Runnable {
        private final Reactor r;

        /** Recibe el reactor. */
        Hidrogeno(Reactor r) {
            this.r = r;
        }

        /** Se anuncia, espera y confirma. */
        @Override
        public void run() {
            try {
                dormir(0, 100);
                r.llegaH.release();
                r.pasaH.acquire();
                r.hechoH.release();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: un oxígeno. */
    static class Oxigeno implements Runnable {
        private final Reactor r;

        /** Recibe el reactor. */
        Oxigeno(Reactor r) {
            this.r = r;
        }

        /** Junta dos hidrógenos y forma la molécula. */
        @Override
        public void run() {
            try {
                dormir(0, 100);
                r.turnoOxigeno.acquire();
                r.llegaH.acquire(2);
                System.out.println("Molécula " + ++r.moleculas);
                r.pasaH.release(2);
                r.hechoH.acquire(2);
                r.turnoOxigeno.release();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza los átomos. */
    public static void main(String[] args) throws InterruptedException {
        Reactor r = new Reactor();
        List<Runnable> tareas = new ArrayList<>();
        for (int i = 0; i < 30; i++) {
            tareas.add(i < 20 ? new Hidrogeno(r) : new Oxigeno(r));
        }
        ejecutar(tareas);
        System.out.println("Moléculas: " + r.moleculas + " (esperado 10)");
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
