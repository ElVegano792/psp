package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ENUNCIADO
 *
 * Un parking tiene 5 plazas. Llegan 20 coches. Cada uno espera como máximo 300 ms a que
 * haya plaza; si no la consigue, se marcha. Si entra, permanece de 200 a 500 ms. Las
 * plazas se asignan por orden de llegada. Indica cuántos aparcan y cuántos se van.
 *
 * CLAVES: Semaphore justo y tryAcquire con tiempo límite; AtomicInteger para contar.
 */
public class Ej14_ParkingConPaciencia {

    /** HILO: un coche. */
    static class Coche implements Runnable {
        private final Semaphore plazas;
        private final AtomicInteger aparcados;
        private final AtomicInteger marchados;

        /** Recibe las plazas y los dos contadores compartidos. */
        Coche(Semaphore plazas, AtomicInteger aparcados, AtomicInteger marchados) {
            this.plazas = plazas;
            this.aparcados = aparcados;
            this.marchados = marchados;
        }

        /** Intenta aparcar. */
        @Override
        public void run() {
            try {
                dormir(0, 600);
                if (!plazas.tryAcquire(300, TimeUnit.MILLISECONDS)) {
                    marchados.incrementAndGet();
                    return; // no tiene permiso: NO debe hacer release
                }
                try {
                    aparcados.incrementAndGet();
                    dormir(200, 500);
                } finally {
                    plazas.release();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza los coches. */
    public static void main(String[] args) throws InterruptedException {
        Semaphore plazas = new Semaphore(5, true); // true = orden de llegada
        AtomicInteger aparcados = new AtomicInteger();
        AtomicInteger marchados = new AtomicInteger();
        List<Runnable> tareas = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            tareas.add(new Coche(plazas, aparcados, marchados));
        }
        ejecutar(tareas);
        System.out.println("Aparcan: " + aparcados + ", se van: " + marchados + " (suman 20)");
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
