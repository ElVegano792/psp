package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Un subastador saca 5 artículos, uno tras otro. En cada ronda los 4 postores hacen una
 * puja (de 10 a 100 euros). Cuando han pujado todos, el subastador anuncia el ganador y
 * pasa al siguiente. Indica la recaudación.
 *
 * CLAVES: RONDAS: uno anuncia, todos responden, el primero espera a todos.
 */
public class Ej39_Subasta {

    /** MONITOR: la sala. */
    static class Sala {
        private int ronda = 0;
        private int pujas = 0;
        private int mejor = 0;

        /** El subastador abre ronda, espera 4 pujas y devuelve la mayor. */
        synchronized int subastar() throws InterruptedException {
            ronda++;
            pujas = 0;
            mejor = 0;
            notifyAll();
            while (pujas < 4) {
                wait();
            }
            return mejor;
        }

        /** El postor espera a que se abra la ronda indicada. */
        synchronized void esperarRonda(int n) throws InterruptedException {
            while (ronda < n) {
                wait();
            }
        }

        /** Registra una puja. */
        synchronized void pujar(int euros) {
            mejor = Math.max(mejor, euros);
            pujas++;
            notifyAll();
        }
    }

    /** HILO: un postor. */
    static class Postor implements Runnable {
        private final Sala s;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Postor(Sala s) {
            this.s = s;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                for (int r = 1; r <= 5; r++) {
                    s.esperarRonda(r);
                    dormir(10, 50);
                    s.pujar(ThreadLocalRandom.current().nextInt(10, 101));
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: el subastador. */
    static class Subastador implements Runnable {
        private final Sala s;
        int total = 0;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Subastador(Sala s) {
            this.s = s;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                for (int r = 1; r <= 5; r++) {
                    int precio = s.subastar();
                    System.out.println("Artículo " + r + " vendido por " + precio);
                    total += precio;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza la subasta. */
    public static void main(String[] args) throws InterruptedException {
        Sala s = new Sala();
        Subastador sub = new Subastador(s);
        ejecutar(List.of(sub, new Postor(s), new Postor(s), new Postor(s), new Postor(s)));
        System.out.println("Recaudación: " + sub.total);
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
