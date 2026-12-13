package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Un supermercado tiene 3 cajas, cada una con su cola y su cajera. 24 clientes llegan y se
 * ponen en la cola más corta. Cada cobro dura de 30 a 70 ms. Las cajeras terminan cuando
 * no queden clientes por llegar ni en su cola. Indica los clientes de cada caja.
 *
 * CLAVES: varias colas en un mismo monitor.
 */
public class Ej41_Supermercado {

    /** MONITOR: las colas. */
    static class Super {
        private final List<Queue<Integer>> colas = List.of(new ArrayDeque<>(), new ArrayDeque<>(), new ArrayDeque<>());
        private int porLlegar = 24;

        /** El cliente elige la cola más corta. */
        synchronized void ponerse(int id) {
            Queue<Integer> corta = colas.get(0);
            for (Queue<Integer> c : colas) {
                if (c.size() < corta.size()) {
                    corta = c;
                }
            }
            corta.add(id);
            porLlegar--;
            notifyAll();
        }

        /** La cajera coge al siguiente de SU cola, o null si ha acabado. */
        synchronized Integer atender(int caja) throws InterruptedException {
            while (colas.get(caja).isEmpty() && porLlegar > 0) {
                wait();
            }
            return colas.get(caja).poll();
        }
    }

    /** HILO: un cliente. */
    static class Cliente implements Runnable {
        private final Super s;
        private final int id;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Cliente(Super s, int id) {
            this.s = s;
            this.id = id;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                dormir(0, 300);
                s.ponerse(id);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: una cajera. */
    static class Cajera implements Runnable {
        private final Super s;
        private final int caja;
        int cobrados = 0;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Cajera(Super s, int caja) {
            this.s = s;
            this.caja = caja;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                while (s.atender(caja) != null) {
                    dormir(30, 70);
                    cobrados++;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza el supermercado. */
    public static void main(String[] args) throws InterruptedException {
        Super s = new Super();
        List<Cajera> cajeras = List.of(new Cajera(s, 0), new Cajera(s, 1), new Cajera(s, 2));
        List<Runnable> tareas = new ArrayList<>(cajeras);
        for (int i = 0; i < 24; i++) {
            tareas.add(new Cliente(s, i));
        }
        ejecutar(tareas);
        cajeras.forEach(c -> System.out.println("Cobrados: " + c.cobrados));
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
