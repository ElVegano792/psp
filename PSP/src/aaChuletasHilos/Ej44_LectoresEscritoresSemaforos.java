package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * 5 lectores consultan un marcador 4 veces y 2 árbitros lo actualizan 3 veces. Varios
 * lectores pueden mirar a la vez; un árbitro necesita estar solo. Resuélvelo con semáforos
 * y sin que los árbitros sufran inanición.
 *
 * CLAVES: torno + 'el primer lector cierra, el último abre'.
 */
public class Ej44_LectoresEscritoresSemaforos {

    /** Recurso compartido. */
    static class Marcador {
        final Semaphore torno = new Semaphore(1, true);
        final Semaphore acceso = new Semaphore(1);
        private final Semaphore mutex = new Semaphore(1);
        private int lectores = 0;
        int puntos = 0;

        /** Entra un lector. */
        void abrirLectura() throws InterruptedException {
            torno.acquire();
            torno.release();
            mutex.acquire();
            if (++lectores == 1) {
                acceso.acquire();
            }
            mutex.release();
        }

        /** Sale un lector. */
        void cerrarLectura() throws InterruptedException {
            mutex.acquire();
            if (--lectores == 0) {
                acceso.release();
            }
            mutex.release();
        }
    }

    /** HILO: un lector. */
    static class Lector implements Runnable {
        private final Marcador m;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Lector(Marcador m) {
            this.m = m;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                for (int i = 0; i < 4; i++) {
                    dormir(10, 50);
                    m.abrirLectura();
                    System.out.println("Veo " + m.puntos);
                    dormir(10, 30);
                    m.cerrarLectura();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: un árbitro. */
    static class Arbitro implements Runnable {
        private final Marcador m;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Arbitro(Marcador m) {
            this.m = m;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                for (int i = 0; i < 3; i++) {
                    dormir(20, 60);
                    m.torno.acquire(); // corta el paso a nuevos lectores
                    m.acceso.acquire();
                    m.puntos++;
                    m.acceso.release();
                    m.torno.release();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza el partido. */
    public static void main(String[] args) throws InterruptedException {
        Marcador m = new Marcador();
        List<Runnable> tareas = new ArrayList<>(List.of(new Arbitro(m), new Arbitro(m)));
        for (int i = 0; i < 5; i++) {
            tareas.add(new Lector(m));
        }
        ejecutar(tareas);
        System.out.println("Marcador: " + m.puntos + " (esperado 6)");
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
