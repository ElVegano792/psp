package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * 2 clasificadores dejan 30 paquetes cada uno (peso de 5 a 40 kg) en una cinta donde caben
 * 10. 2 furgonetas con carga máxima de 100 kg cargan paquetes en orden de llegada; cuando
 * el siguiente no cabe, salen a repartir (150 ms) y vuelven. Cuando no queden paquetes ni
 * clasificadores, hacen el último reparto y terminan. Indica viajes y kilos por furgoneta.
 *
 * CLAVES: monitor donde el consumidor coge VARIOS elementos hasta llenarse.
 */
public class Ej12_Furgonetas {

    /** MONITOR: la cinta de paquetes. */
    static class Cinta {
        private final Queue<Integer> paquetes = new ArrayDeque<>();
        private int activos = 2;

        /** Deja un paquete cuando haya sitio. */
        synchronized void dejar(int peso) throws InterruptedException {
            while (paquetes.size() == 10) {
                wait();
            }
            paquetes.add(peso);
            notifyAll();
        }

        /** Devuelve el peso del siguiente paquete si cabe; -1 si toca salir. */
        synchronized int cargar(int hueco) throws InterruptedException {
            while (paquetes.isEmpty() && activos > 0) {
                wait();
            }
            if (paquetes.isEmpty() || paquetes.peek() > hueco) {
                return -1;
            }
            notifyAll();
            return paquetes.poll();
        }

        /** Un clasificador ha terminado. */
        synchronized void terminar() {
            activos--;
            notifyAll();
        }
    }

    /** HILO productor. */
    static class Clasificador implements Runnable {
        private final Cinta cinta;
        int kilos = 0;

        /** Recibe la cinta. */
        Clasificador(Cinta cinta) {
            this.cinta = cinta;
        }

        /** Deja 30 paquetes. */
        @Override
        public void run() {
            try {
                for (int i = 0; i < 30; i++) {
                    dormir(5, 30);
                    int peso = ThreadLocalRandom.current().nextInt(5, 41);
                    cinta.dejar(peso);
                    kilos += peso;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                cinta.terminar();
            }
        }
    }

    /** HILO consumidor. */
    static class Furgoneta implements Runnable {
        private final Cinta cinta;
        int viajes = 0;
        int kilos = 0;

        /** Recibe la cinta. */
        Furgoneta(Cinta cinta) {
            this.cinta = cinta;
        }

        /** Carga y reparte hasta que una carga sale vacía. */
        @Override
        public void run() {
            try {
                int carga;
                while ((carga = llenar()) > 0) {
                    Thread.sleep(150);
                    viajes++;
                    kilos += carga;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        /** Carga paquetes hasta que no quepa más y devuelve los kilos. */
        private int llenar() throws InterruptedException {
            int carga = 0;
            int peso;
            while ((peso = cinta.cargar(100 - carga)) != -1) {
                carga += peso;
            }
            return carga;
        }
    }

    /** Lanza el almacén y comprueba los kilos. */
    public static void main(String[] args) throws InterruptedException {
        Cinta cinta = new Cinta();
        Clasificador c1 = new Clasificador(cinta);
        Clasificador c2 = new Clasificador(cinta);
        Furgoneta f1 = new Furgoneta(cinta);
        Furgoneta f2 = new Furgoneta(cinta);
        ejecutar(List.of(c1, c2, f1, f2));
        System.out.println("Furgoneta 1: " + f1.viajes + " viajes, " + f1.kilos + " kg");
        System.out.println("Furgoneta 2: " + f2.viajes + " viajes, " + f2.kilos + " kg");
        System.out.println("Cuadra: " + (c1.kilos + c2.kilos == f1.kilos + f2.kilos));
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
