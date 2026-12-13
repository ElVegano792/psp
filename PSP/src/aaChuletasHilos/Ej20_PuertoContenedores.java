package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * En un puerto hay 2 muelles y llegan 6 barcos con 5 contenedores cada uno. Cada barco
 * atraca en un muelle y descarga de uno en uno en una explanada donde caben 4
 * contenedores. 3 camiones los recogen y transportan (60 a 120 ms). Los camiones terminan
 * cuando no quede nada. Indica los contenedores de cada camión.
 *
 * CLAVES: dos niveles: recurso limitado (muelles) + productor-consumidor con semáforos.
 */
public class Ej20_PuertoContenedores {

    /** Recurso compartido: la explanada. */
    static class Puerto {
        final Semaphore muelles = new Semaphore(2, true);
        private final Semaphore huecos = new Semaphore(4);
        private final Semaphore disponibles = new Semaphore(0);
        private final Semaphore mutex = new Semaphore(1);
        private int enExplanada = 0;
        private int barcosPendientes = 6;

        /** Un barco deja un contenedor. */
        void descargar() throws InterruptedException {
            huecos.acquire();
            mutex.acquire();
            enExplanada++;
            mutex.release();
            disponibles.release();
        }

        /** El último barco da un permiso extra por camión. */
        void barcoTermina() throws InterruptedException {
            mutex.acquire();
            if (--barcosPendientes == 0) {
                disponibles.release(3);
            }
            mutex.release();
        }

        /** Un camión coge un contenedor. False si ya no quedan. */
        boolean cargar() throws InterruptedException {
            disponibles.acquire();
            mutex.acquire();
            boolean hay = enExplanada > 0;
            if (hay) {
                enExplanada--;
                huecos.release();
            }
            mutex.release();
            return hay;
        }
    }

    /** HILO productor. */
    static class Barco implements Runnable {
        private final Puerto puerto;

        /** Recibe el puerto. */
        Barco(Puerto puerto) {
            this.puerto = puerto;
        }

        /** Atraca, descarga 5 y zarpa. */
        @Override
        public void run() {
            try {
                puerto.muelles.acquire();
                for (int i = 0; i < 5; i++) {
                    dormir(10, 40);
                    puerto.descargar();
                }
                puerto.muelles.release();
                puerto.barcoTermina();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO consumidor. */
    static class Camion implements Runnable {
        private final Puerto puerto;
        int transportados = 0;

        /** Recibe el puerto. */
        Camion(Puerto puerto) {
            this.puerto = puerto;
        }

        /** Transporta mientras haya carga. */
        @Override
        public void run() {
            try {
                while (puerto.cargar()) {
                    dormir(60, 120);
                    transportados++;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza el puerto. */
    public static void main(String[] args) throws InterruptedException {
        Puerto p = new Puerto();
        List<Camion> camiones = List.of(new Camion(p), new Camion(p), new Camion(p));
        List<Runnable> tareas = new ArrayList<>(camiones);
        for (int i = 0; i < 6; i++) {
            tareas.add(new Barco(p));
        }
        ejecutar(tareas);
        camiones.forEach(c -> System.out.println("Camión: " + c.transportados));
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
