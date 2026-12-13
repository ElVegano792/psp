package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Para fumar hacen falta tabaco, papel y cerillas. Hay 3 fumadores y cada uno tiene
 * infinito de un ingrediente distinto. Un estanquero pone en la mesa los otros dos
 * ingredientes y solo el fumador que tiene el que falta puede cogerlos y fumar. El
 * estanquero no vuelve a poner nada hasta que la mesa está libre. Se hacen 30 rondas.
 *
 * CLAVES: un semáforo por consumidor para despertar EXACTAMENTE al que toca.
 */
public class Ej16_Fumadores {

    static final String[] INGREDIENTES = {"tabaco", "papel", "cerillas"};

    /** Recurso compartido. */
    static class Mesa {
        final Semaphore libre = new Semaphore(1);
        final Semaphore[] turno = {new Semaphore(0), new Semaphore(0), new Semaphore(0)};
        volatile boolean cerrado = false;
    }

    /** HILO productor. */
    static class Estanquero implements Runnable {
        private final Mesa mesa;

        /** Recibe la mesa. */
        Estanquero(Mesa mesa) {
            this.mesa = mesa;
        }

        /** 30 rondas y cierre. */
        @Override
        public void run() {
            try {
                for (int i = 0; i < 30; i++) {
                    mesa.libre.acquire();
                    int falta = ThreadLocalRandom.current().nextInt(3);
                    System.out.println("En la mesa falta " + INGREDIENTES[falta]);
                    mesa.turno[falta].release();
                }
                mesa.libre.acquire(); // espera a que se consuma la última ronda
                mesa.cerrado = true;
                for (Semaphore s : mesa.turno) {
                    s.release(); // despierta a todos para que puedan salir
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO consumidor. */
    static class Fumador implements Runnable {
        private final Mesa mesa;
        private final int tiene;
        int cigarros = 0;

        /** Recibe la mesa y el ingrediente que posee. */
        Fumador(Mesa mesa, int tiene) {
            this.mesa = mesa;
            this.tiene = tiene;
        }

        /** Espera su turno y fuma hasta el cierre. */
        @Override
        public void run() {
            try {
                while (true) {
                    mesa.turno[tiene].acquire();
                    if (mesa.cerrado) {
                        return;
                    }
                    dormir(10, 40);
                    cigarros++;
                    mesa.libre.release();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza el estanco. */
    public static void main(String[] args) throws InterruptedException {
        Mesa mesa = new Mesa();
        List<Fumador> fumadores = List.of(new Fumador(mesa, 0), new Fumador(mesa, 1), new Fumador(mesa, 2));
        List<Runnable> tareas = new ArrayList<>(fumadores);
        tareas.add(new Estanquero(mesa));
        ejecutar(tareas);
        for (int i = 0; i < 3; i++) {
            System.out.println("Fumador con " + INGREDIENTES[i] + ": " + fumadores.get(i).cigarros);
        }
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
