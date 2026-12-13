package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ENUNCIADO
 *
 * Un tiovivo tiene 4 asientos. 20 niños quieren montar 2 veces cada uno. El feriante abre
 * la puerta, espera a que suban 4, lo pone en marcha (80 ms), avisa de que bajen y no abre
 * de nuevo hasta que está vacío.
 *
 * CLAVES: sincronización en grupo con 4 semáforos a 0 (puerta, lleno, fin, vacío).
 */
public class Ej23_Tiovivo {

    /** Semáforos de señalización: todos empiezan sin permisos. */
    static class Tiovivo {
        final Semaphore puerta = new Semaphore(0);
        final Semaphore lleno = new Semaphore(0);
        final Semaphore fin = new Semaphore(0);
        final Semaphore vacio = new Semaphore(0);
        final AtomicInteger montadas = new AtomicInteger();
    }

    /** HILO: el feriante dirige. */
    static class Feriante implements Runnable {
        private final Tiovivo t;

        /** Recibe el tiovivo. */
        Feriante(Tiovivo t) {
            this.t = t;
        }

        /** Hace 10 viajes (20 niños x 2 / 4 asientos). */
        @Override
        public void run() {
            try {
                for (int viaje = 1; viaje <= 10; viaje++) {
                    t.puerta.release(4);
                    t.lleno.acquire(4);
                    System.out.println("Viaje " + viaje);
                    Thread.sleep(80);
                    t.fin.release(4);
                    t.vacio.acquire(4);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: un niño. */
    static class Nino implements Runnable {
        private final Tiovivo t;

        /** Recibe el tiovivo. */
        Nino(Tiovivo t) {
            this.t = t;
        }

        /** Monta 2 veces. */
        @Override
        public void run() {
            try {
                for (int i = 0; i < 2; i++) {
                    t.puerta.acquire();
                    t.montadas.incrementAndGet();
                    t.lleno.release();
                    t.fin.acquire();
                    t.vacio.release();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza el feriante y los niños. */
    public static void main(String[] args) throws InterruptedException {
        Tiovivo t = new Tiovivo();
        List<Runnable> tareas = new ArrayList<>(List.of(new Feriante(t)));
        for (int i = 0; i < 20; i++) {
            tareas.add(new Nino(t));
        }
        ejecutar(tareas);
        System.out.println("Montadas: " + t.montadas + " (esperado 40)");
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
