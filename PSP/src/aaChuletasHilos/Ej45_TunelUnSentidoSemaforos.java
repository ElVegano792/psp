package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ENUNCIADO
 *
 * Un túnel de un solo sentido admite a la vez cualquier número de coches del mismo
 * sentido, pero nunca de sentidos contrarios. Circulan 10 coches por cada lado, 2 veces
 * cada uno. Resuélvelo con semáforos y sin inanición.
 *
 * CLAVES: dos 'interruptores' (uno por sentido) sobre un mismo semáforo.
 */
public class Ej45_TunelUnSentidoSemaforos {

    /** El túnel. */
    static class Tunel {
        private final Semaphore torno = new Semaphore(1, true);
        private final Semaphore vacio = new Semaphore(1);
        private final Semaphore[] mutex = {new Semaphore(1), new Semaphore(1)};
        private final int[] dentro = new int[2];
        final AtomicInteger cruces = new AtomicInteger();

        /** Entra en el sentido s; el primero ocupa el túnel. */
        void entrar(int s) throws InterruptedException {
            torno.acquire();
            mutex[s].acquire();
            if (++dentro[s] == 1) {
                vacio.acquire();
            }
            mutex[s].release();
            torno.release();
        }

        /** Sale; el último libera el túnel. */
        void salir(int s) throws InterruptedException {
            mutex[s].acquire();
            cruces.incrementAndGet();
            if (--dentro[s] == 0) {
                vacio.release();
            }
            mutex[s].release();
        }
    }

    /** HILO: un coche. */
    static class Coche implements Runnable {
        private final Tunel t;
        private final int s;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Coche(Tunel t, int s) {
            this.t = t;
            this.s = s;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                for (int i = 0; i < 2; i++) {
                    dormir(0, 100);
                    t.entrar(s);
                    dormir(20, 50);
                    t.salir(s);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza los coches. */
    public static void main(String[] args) throws InterruptedException {
        Tunel t = new Tunel();
        List<Runnable> tareas = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            tareas.add(new Coche(t, i % 2));
        }
        ejecutar(tareas);
        System.out.println("Cruces: " + t.cruces + " (esperado 40)");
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
