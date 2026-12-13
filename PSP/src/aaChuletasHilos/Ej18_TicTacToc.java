package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * 3 hilos deben escribir TIC, TAC y TOC siempre en ese orden, 10 veces cada uno, y numerar
 * cada línea con un contador compartido del 1 al 30.
 *
 * CLAVES: anillo de semáforos: cada hilo da el permiso al siguiente.
 */
public class Ej18_TicTacToc {

    static int linea = 0; // no necesita mutex: solo escribe quien tiene el turno

    /** HILO: escribe una palabra cuando le toca. */
    static class Voz implements Runnable {
        private final String palabra;
        private final Semaphore mio;
        private final Semaphore siguiente;

        /** Recibe la palabra, su semáforo y el del que va detrás. */
        Voz(String palabra, Semaphore mio, Semaphore siguiente) {
            this.palabra = palabra;
            this.mio = mio;
            this.siguiente = siguiente;
        }

        /** 10 turnos. */
        @Override
        public void run() {
            try {
                for (int i = 0; i < 10; i++) {
                    mio.acquire();
                    System.out.println(++linea + " " + palabra);
                    siguiente.release();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Solo el primer semáforo empieza con permiso. */
    public static void main(String[] args) throws InterruptedException {
        Semaphore tic = new Semaphore(1);
        Semaphore tac = new Semaphore(0);
        Semaphore toc = new Semaphore(0);
        ejecutar(List.of(new Voz("TIC", tic, tac), new Voz("TAC", tac, toc), new Voz("TOC", toc, tic)));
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
