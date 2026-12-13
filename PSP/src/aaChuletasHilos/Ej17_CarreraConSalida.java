package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Corren 8 atletas. Ninguno puede salir hasta que todos estén preparados y el juez dé la
 * salida. A mitad de carrera hay un punto de reagrupamiento: nadie continúa hasta que han
 * llegado los 8. Muestra la clasificación final.
 *
 * CLAVES: Semaphore(0) como señal de salida y barrera hecha con semáforos.
 */
public class Ej17_CarreraConSalida {

    /** Recurso compartido de la carrera. */
    static class Carrera {
        final Semaphore preparados = new Semaphore(0);
        final Semaphore salida = new Semaphore(0);
        private final Semaphore mutex = new Semaphore(1);
        private final Semaphore barrera = new Semaphore(0);
        private int enReagrupamiento = 0;
        final List<Integer> clasificacion = new ArrayList<>();

        /** Espera a que lleguen los 8; el último abre la barrera. */
        void reagrupar() throws InterruptedException {
            mutex.acquire();
            if (++enReagrupamiento == 8) {
                barrera.release(8);
            }
            mutex.release(); // ¡soltar el mutex ANTES de esperar en la barrera!
            barrera.acquire();
        }

        /** Anota la llegada a meta. */
        void llegar(int dorsal) throws InterruptedException {
            mutex.acquire();
            clasificacion.add(dorsal);
            mutex.release();
        }
    }

    /** HILO: un atleta. */
    static class Atleta implements Runnable {
        private final Carrera carrera;
        private final int dorsal;

        /** Recibe la carrera y su dorsal. */
        Atleta(Carrera carrera, int dorsal) {
            this.carrera = carrera;
            this.dorsal = dorsal;
        }

        /** Se prepara, corre los dos tramos y llega. */
        @Override
        public void run() {
            try {
                dormir(10, 100);
                carrera.preparados.release();
                carrera.salida.acquire();
                dormir(100, 300);
                carrera.reagrupar();
                dormir(100, 300);
                carrera.llegar(dorsal);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: el juez. */
    static class Juez implements Runnable {
        private final Carrera carrera;

        /** Recibe la carrera. */
        Juez(Carrera carrera) {
            this.carrera = carrera;
        }

        /** Espera 8 avisos y da la salida. */
        @Override
        public void run() {
            try {
                carrera.preparados.acquire(8);
                System.out.println("¡YA!");
                carrera.salida.release(8);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza la carrera. */
    public static void main(String[] args) throws InterruptedException {
        Carrera c = new Carrera();
        List<Runnable> tareas = new ArrayList<>(List.of(new Juez(c)));
        for (int i = 1; i <= 8; i++) {
            tareas.add(new Atleta(c, i));
        }
        ejecutar(tareas);
        System.out.println("Clasificación: " + c.clasificacion);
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
