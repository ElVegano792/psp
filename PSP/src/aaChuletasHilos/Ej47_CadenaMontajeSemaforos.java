package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ENUNCIADO
 *
 * La cadena de montaje de la práctica IV con semáforos: un robot coloca 20 productos de
 * tipo 1, 2 o 3 (0 a 250 ms) en una cinta de 3 posiciones. 3 empaquetadores, uno por tipo,
 * retiran (100 ms) y empaquetan (0 a 500 ms) solo los suyos. No debe quedar nada en la
 * cinta.
 *
 * CLAVES: un semáforo por tipo + uno de huecos; permiso extra como señal de fin.
 */
public class Ej47_CadenaMontajeSemaforos {

    /** La cinta. */
    static class Cinta {
        final Semaphore huecos = new Semaphore(3);
        final Semaphore[] hay = {new Semaphore(0), new Semaphore(0), new Semaphore(0)};
        final AtomicInteger[] pendientes = {new AtomicInteger(), new AtomicInteger(), new AtomicInteger()};
        final AtomicInteger total = new AtomicInteger();
    }

    /** HILO: el colocador. */
    static class Colocador implements Runnable {
        private final Cinta c;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Colocador(Cinta c) {
            this.c = c;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                for (int i = 0; i < 20; i++) {
                    dormir(0, 250);
                    int tipo = ThreadLocalRandom.current().nextInt(3);
                    c.huecos.acquire();
                    c.pendientes[tipo].incrementAndGet();
                    c.hay[tipo].release();
                }
                for (Semaphore s : c.hay) {
                    s.release(); // permiso sin producto = fin
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: un empaquetador. */
    static class Empaquetador implements Runnable {
        private final Cinta c;
        private final int tipo;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Empaquetador(Cinta c, int tipo) {
            this.c = c;
            this.tipo = tipo;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                while (true) {
                    c.hay[tipo].acquire();
                    if (c.pendientes[tipo].get() == 0) {
                        return;
                    }
                    c.pendientes[tipo].decrementAndGet();
                    Thread.sleep(100);
                    c.huecos.release();
                    dormir(0, 500);
                    c.total.incrementAndGet();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza la cadena. */
    public static void main(String[] args) throws InterruptedException {
        Cinta c = new Cinta();
        ejecutar(List.of(new Colocador(c), new Empaquetador(c, 0), new Empaquetador(c, 1), new Empaquetador(c, 2)));
        System.out.println("Empaquetados: " + c.total + " (esperado 20)");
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
