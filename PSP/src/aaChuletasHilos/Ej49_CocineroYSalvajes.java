package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ENUNCIADO
 *
 * Una tribu de 6 salvajes come de una olla con 5 raciones. Cada salvaje come 5 veces.
 * Cuando un salvaje encuentra la olla vacía, despierta al cocinero, que la rellena. Hazlo
 * con semáforos.
 *
 * CLAVES: el comedero del Ej28 con semáforos.
 */
public class Ej49_CocineroYSalvajes {

    /** La olla. */
    static class Olla {
        final Semaphore mutex = new Semaphore(1);
        final Semaphore vacia = new Semaphore(0);
        final Semaphore llena = new Semaphore(0);
        final AtomicInteger salvajes = new AtomicInteger(6);
        int raciones = 5;
        int rellenos = 0;
    }

    /** HILO: un salvaje. */
    static class Salvaje implements Runnable {
        private final Olla o;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Salvaje(Olla o) {
            this.o = o;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                for (int i = 0; i < 5; i++) {
                    dormir(10, 40);
                    o.mutex.acquire();
                    if (o.raciones == 0) {
                        o.vacia.release();
                        o.llena.acquire(); // espera con el mutex: nadie más debe pasar
                    }
                    o.raciones--;
                    o.mutex.release();
                }
                if (o.salvajes.decrementAndGet() == 0) {
                    o.vacia.release(); // despierta al cocinero para que se vaya
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: el cocinero. */
    static class Cocinero implements Runnable {
        private final Olla o;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Cocinero(Olla o) {
            this.o = o;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                while (true) {
                    o.vacia.acquire();
                    if (o.salvajes.get() == 0) {
                        return;
                    }
                    Thread.sleep(50);
                    o.raciones = 5;
                    o.rellenos++;
                    o.llena.release();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza la tribu. */
    public static void main(String[] args) throws InterruptedException {
        Olla o = new Olla();
        List<Runnable> tareas = new ArrayList<>(List.of(new Cocinero(o)));
        for (int i = 0; i < 6; i++) {
            tareas.add(new Salvaje(o));
        }
        ejecutar(tareas);
        System.out.println("Rellenos: " + o.rellenos + " (esperado 5)");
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
