package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Los náufragos de la práctica III con semáforos: entre 80 y 100 náufragos, 5 barcas de 5
 * plazas, una playa donde caben 2 barcas. Embarcar tarda 100 a 150 ms y el viaje 90 a 100
 * ms. La barca 1 tiene prioridad para entrar en la playa. Indica lo rescatado por cada
 * barca.
 *
 * CLAVES: prioridad con semáforos cediendo el hueco directamente.
 */
public class Ej48_RescateConSemaforos {

    /** La playa y la isla. */
    static class Playa {
        private final Semaphore mutex = new Semaphore(1);
        private final Semaphore colaExperta = new Semaphore(0);
        private final Semaphore colaNormal = new Semaphore(0, true);
        private int huecos = 2;
        private boolean expertaEsperando = false;
        private int normalesEsperando = 0;
        int naufragos = ThreadLocalRandom.current().nextInt(80, 101);

        /** Entra o hace cola. */
        void entrar(boolean experta) throws InterruptedException {
            mutex.acquire();
            if (huecos > 0) {
                huecos--;
                mutex.release();
                return;
            }
            if (experta) {
                expertaEsperando = true;
            } else {
                normalesEsperando++;
            }
            mutex.release();
            (experta ? colaExperta : colaNormal).acquire();
        }

        /** Sube hasta 5 náufragos. */
        int embarcar() throws InterruptedException {
            mutex.acquire();
            int n = Math.min(5, naufragos);
            naufragos -= n;
            mutex.release();
            return n;
        }

        /** Cede el hueco: primero a la experta. */
        void salir() throws InterruptedException {
            mutex.acquire();
            if (expertaEsperando) {
                expertaEsperando = false;
                colaExperta.release();
            } else if (normalesEsperando > 0) {
                normalesEsperando--;
                colaNormal.release();
            } else {
                huecos++;
            }
            mutex.release();
        }
    }

    /** HILO: una barca. */
    static class Barca implements Runnable {
        private final Playa p;
        private final int id;
        int rescatados = 0;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Barca(Playa p, int id) {
            this.p = p;
            this.id = id;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                int n;
                do {
                    p.entrar(id == 1);
                    n = p.embarcar();
                    if (n > 0) {
                        dormir(100, 150);
                    }
                    p.salir();
                    if (n > 0) {
                        dormir(90, 100);
                        rescatados += n;
                    }
                } while (n > 0);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza el rescate. */
    public static void main(String[] args) throws InterruptedException {
        Playa p = new Playa();
        int total = p.naufragos;
        List<Barca> barcas = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            barcas.add(new Barca(p, i));
        }
        ejecutar(new ArrayList<>(barcas));
        barcas.forEach(b -> System.out.println("Barca " + b.id + ": " + b.rescatados));
        System.out.println("Total: " + barcas.stream().mapToInt(b -> b.rescatados).sum() + " de " + total);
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
