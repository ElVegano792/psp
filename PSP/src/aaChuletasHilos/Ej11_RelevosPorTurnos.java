package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * 4 corredores de un equipo dan 5 vueltas de relevos. El testigo debe pasar siempre en
 * orden 1, 2, 3, 4, 1... Cada tramo dura de 20 a 60 ms. Los 4 hilos se lanzan a la vez y
 * no se puede usar join(). Muestra los tramos corridos por cada uno.
 *
 * CLAVES: monitor con TURNO: cada hilo espera hasta que sea su número.
 */
public class Ej11_RelevosPorTurnos {

    /** MONITOR: el testigo. */
    static class Testigo {
        private int turno = 0;

        /** Espera a que sea el turno del corredor id. */
        synchronized void esperarTurno(int id) throws InterruptedException {
            while (turno != id) {
                wait();
            }
        }

        /** Pasa el testigo al siguiente. */
        synchronized void pasar() {
            turno = (turno + 1) % 4;
            notifyAll(); // notify() podría despertar al que no toca
        }
    }

    /** HILO: un corredor. */
    static class Corredor implements Runnable {
        private final Testigo testigo;
        private final int id;
        int tramos = 0;

        /** Recibe el testigo y su posición (0 a 3). */
        Corredor(Testigo testigo, int id) {
            this.testigo = testigo;
            this.id = id;
        }

        /** Corre 5 tramos, uno en cada turno suyo. */
        @Override
        public void run() {
            try {
                for (int v = 1; v <= 5; v++) {
                    testigo.esperarTurno(id);
                    System.out.println("Vuelta " + v + ": corre " + (id + 1));
                    dormir(20, 60);
                    tramos++;
                    testigo.pasar();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza el equipo. */
    public static void main(String[] args) throws InterruptedException {
        Testigo t = new Testigo();
        List<Corredor> equipo = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            equipo.add(new Corredor(t, i));
        }
        ejecutar(new ArrayList<>(equipo));
        equipo.forEach(c -> System.out.println("Tramos: " + c.tramos));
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
