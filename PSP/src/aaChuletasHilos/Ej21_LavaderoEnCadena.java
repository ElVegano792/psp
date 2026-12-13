package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ENUNCIADO
 *
 * Un lavadero tiene 2 boxes de lavado, una zona de espera para 3 coches y 2 secadores. 15
 * coches se lavan (50 a 100 ms) y después se secan (80 a 150 ms). Un coche no puede dejar
 * el box hasta que haya sitio en la zona de espera. Indica el tiempo total.
 *
 * CLAVES: cadena de etapas: no sueltes un recurso hasta tener el siguiente.
 */
public class Ej21_LavaderoEnCadena {

    /** Instalaciones: un semáforo por recurso. */
    static class Lavadero {
        final Semaphore boxes = new Semaphore(2, true);
        final Semaphore espera = new Semaphore(3, true);
        final Semaphore secadores = new Semaphore(2, true);
        final AtomicInteger terminados = new AtomicInteger();
    }

    /** HILO: un coche que recorre las etapas. */
    static class Coche implements Runnable {
        private final Lavadero lavadero;
        private final int id;

        /** Recibe el lavadero y su número. */
        Coche(Lavadero lavadero, int id) {
            this.lavadero = lavadero;
            this.id = id;
        }

        /** Lava y seca. */
        @Override
        public void run() {
            try {
                lavar();
                secar();
                lavadero.terminados.incrementAndGet();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        /** Usa un box y no lo suelta hasta tener sitio en la espera. */
        private void lavar() throws InterruptedException {
            lavadero.boxes.acquire();
            System.out.println("Coche " + id + " lavando");
            dormir(50, 100);
            lavadero.espera.acquire();
            lavadero.boxes.release();
        }

        /** Coge un secador, deja la zona de espera y se seca. */
        private void secar() throws InterruptedException {
            lavadero.secadores.acquire();
            lavadero.espera.release();
            System.out.println("Coche " + id + " secando");
            dormir(80, 150);
            lavadero.secadores.release();
        }
    }

    /** Lanza los coches y mide el tiempo. */
    public static void main(String[] args) throws InterruptedException {
        Lavadero l = new Lavadero();
        List<Runnable> tareas = new ArrayList<>();
        for (int i = 1; i <= 15; i++) {
            tareas.add(new Coche(l, i));
        }
        long inicio = System.currentTimeMillis();
        ejecutar(tareas);
        System.out.println("Coches terminados: " + l.terminados + " en " + (System.currentTimeMillis() - inicio) + " ms");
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
