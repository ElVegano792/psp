package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Un ferry tiene 10 unidades de espacio. Un coche ocupa 1 y un camión 3. Hay 12 coches y 4
 * camiones esperando cruzar. El ferry zarpa cuando está lleno, cuando llega un vehículo
 * que ya no cabe o cuando no queda nadie por embarcar. Cruzar y volver tarda 100 ms y los
 * vehículos no terminan hasta llegar. Indica la carga de cada viaje.
 *
 * CLAVES: monitor con un hilo 'director' (el ferry) que decide cuándo arrancar.
 */
public class Ej27_Ferry {

    /** MONITOR: el ferry. */
    static class Ferry {
        private boolean abierto = false;
        private boolean salirYa = false;
        private int ocupado = 0;
        private int viajes = 0;
        private int porEmbarcar = 16;

        /** El vehículo embarca y espera a que termine su travesía. */
        synchronized void cruzar(int tam) throws InterruptedException {
            while (!abierto || ocupado + tam > 10) {
                if (abierto && !salirYa) {
                    salirYa = true; // no quepo: que zarpe
                    notifyAll();
                }
                wait();
            }
            ocupado += tam;
            porEmbarcar--;
            int miViaje = viajes + 1;
            notifyAll();
            while (viajes < miViaje) {
                wait();
            }
        }

        /** Abre la rampa y devuelve la carga al zarpar (0 = no queda nadie). */
        synchronized int cargar() throws InterruptedException {
            abierto = true;
            salirYa = false;
            notifyAll();
            while (ocupado < 10 && !salirYa && porEmbarcar > 0) {
                wait();
            }
            abierto = false;
            return ocupado;
        }

        /** Fin de la travesía. */
        synchronized void descargar() {
            viajes++;
            ocupado = 0;
            notifyAll();
        }
    }

    /** HILO: el capitán. */
    static class Capitan implements Runnable {
        private final Ferry ferry;
        final List<Integer> cargas = new ArrayList<>();

        /** Recibe el ferry. */
        Capitan(Ferry ferry) {
            this.ferry = ferry;
        }

        /** Hace viajes mientras haya carga. */
        @Override
        public void run() {
            try {
                int carga;
                while ((carga = ferry.cargar()) > 0) {
                    cargas.add(carga);
                    Thread.sleep(100);
                    ferry.descargar();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: un vehículo. */
    static class Vehiculo implements Runnable {
        private final Ferry ferry;
        private final int tam;

        /** Recibe el ferry y su tamaño. */
        Vehiculo(Ferry ferry, int tam) {
            this.ferry = ferry;
            this.tam = tam;
        }

        /** Llega y cruza. */
        @Override
        public void run() {
            try {
                dormir(0, 300);
                ferry.cruzar(tam);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza el ferry. */
    public static void main(String[] args) throws InterruptedException {
        Ferry ferry = new Ferry();
        Capitan capitan = new Capitan(ferry);
        List<Runnable> tareas = new ArrayList<>(List.of(capitan));
        for (int i = 0; i < 16; i++) {
            tareas.add(new Vehiculo(ferry, i < 4 ? 3 : 1));
        }
        ejecutar(tareas);
        System.out.println("Cargas: " + capitan.cargas + " (suman 24)");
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
