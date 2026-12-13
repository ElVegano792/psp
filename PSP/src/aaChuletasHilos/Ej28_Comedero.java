package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * En un nido hay 5 pajaritos que comen de un comedero con 6 gusanos. Cada pajarito come 6
 * veces. Cuando el comedero se vacía, avisan a la madre, que sale a por comida (100 ms) y
 * lo vuelve a llenar. La madre solo actúa si está vacío y termina cuando los pajaritos han
 * acabado.
 *
 * CLAVES: el productor solo trabaja cuando el consumidor le avisa de que no queda nada.
 */
public class Ej28_Comedero {

    /** MONITOR: el comedero. */
    static class Comedero {
        private int gusanos = 6;
        private int hambrientos = 5;
        int rellenos = 0;

        /** Un pajarito come un gusano. */
        synchronized void comer() throws InterruptedException {
            while (gusanos == 0) {
                wait();
            }
            if (--gusanos == 0) {
                notifyAll(); // avisa a la madre
            }
        }

        /** La madre espera a que se vacíe. False si ya no hace falta. */
        synchronized boolean esperarVacio() throws InterruptedException {
            while (gusanos > 0 && hambrientos > 0) {
                wait();
            }
            return hambrientos > 0;
        }

        /** Rellena el comedero. */
        synchronized void rellenar() {
            gusanos = 6;
            rellenos++;
            notifyAll();
        }

        /** Un pajarito ya no tiene hambre. */
        synchronized void saciado() {
            hambrientos--;
            notifyAll();
        }
    }

    /** HILO: la madre. */
    static class Madre implements Runnable {
        private final Comedero comedero;

        /** Recibe el comedero. */
        Madre(Comedero comedero) {
            this.comedero = comedero;
        }

        /** Rellena cuando hace falta. */
        @Override
        public void run() {
            try {
                while (comedero.esperarVacio()) {
                    Thread.sleep(100);
                    comedero.rellenar();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: un pajarito. */
    static class Pajarito implements Runnable {
        private final Comedero comedero;

        /** Recibe el comedero. */
        Pajarito(Comedero comedero) {
            this.comedero = comedero;
        }

        /** Come 6 veces. */
        @Override
        public void run() {
            try {
                for (int i = 0; i < 6; i++) {
                    comedero.comer();
                    dormir(20, 80);
                }
                comedero.saciado();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza el nido. */
    public static void main(String[] args) throws InterruptedException {
        Comedero c = new Comedero();
        List<Runnable> tareas = new ArrayList<>(List.of(new Madre(c)));
        for (int i = 0; i < 5; i++) {
            tareas.add(new Pajarito(c));
        }
        ejecutar(tareas);
        System.out.println("Veces rellenado: " + c.rellenos);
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
