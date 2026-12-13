package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Una fábrica trabaja en 3 etapas: 1 cortador produce 20 piezas, 2 pintores las pintan y 1
 * empaquetador las empaqueta. Entre etapa y etapa hay una mesa con sitio para 3 piezas.
 * Todos deben terminar solos al acabar el trabajo.
 *
 * CLAVES: buffers encadenados y 'píldora venenosa' (un -1 significa: se acabó).
 */
public class Ej35_FabricaTresEtapas {

    static final int FIN = -1;

    /** Buffer limitado hecho con semáforos; se reutiliza en las dos mesas. */
    static class Mesa {
        private final Queue<Integer> piezas = new ArrayDeque<>();
        private final Semaphore huecos = new Semaphore(3);
        private final Semaphore hay = new Semaphore(0);
        private final Semaphore mutex = new Semaphore(1);

        /** Deja una pieza. */
        void poner(int pieza) throws InterruptedException {
            huecos.acquire();
            mutex.acquire();
            piezas.add(pieza);
            mutex.release();
            hay.release();
        }

        /** Coge una pieza. */
        int sacar() throws InterruptedException {
            hay.acquire();
            mutex.acquire();
            int pieza = piezas.remove();
            mutex.release();
            huecos.release();
            return pieza;
        }
    }

    /** HILO: primera etapa. */
    static class Cortador implements Runnable {
        private final Mesa salida;

        /** Recibe su mesa de salida. */
        Cortador(Mesa salida) {
            this.salida = salida;
        }

        /** Corta 20 piezas y manda un FIN por cada pintor. */
        @Override
        public void run() {
            try {
                for (int i = 1; i <= 20; i++) {
                    dormir(5, 20);
                    salida.poner(i);
                }
                salida.poner(FIN);
                salida.poner(FIN);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: segunda etapa. */
    static class Pintor implements Runnable {
        private final Mesa entrada;
        private final Mesa salida;
        int pintadas = 0;

        /** Recibe las dos mesas. */
        Pintor(Mesa entrada, Mesa salida) {
            this.entrada = entrada;
            this.salida = salida;
        }

        /** Pinta hasta recibir FIN y lo reenvía. */
        @Override
        public void run() {
            try {
                int pieza;
                while ((pieza = entrada.sacar()) != FIN) {
                    dormir(20, 50);
                    pintadas++;
                    salida.poner(pieza);
                }
                salida.poner(FIN);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: tercera etapa. */
    static class Empaquetador implements Runnable {
        private final Mesa entrada;
        int empaquetadas = 0;

        /** Recibe su mesa de entrada. */
        Empaquetador(Mesa entrada) {
            this.entrada = entrada;
        }

        /** Empaqueta hasta recibir el FIN de los dos pintores. */
        @Override
        public void run() {
            try {
                int fines = 0;
                while (fines < 2) {
                    if (entrada.sacar() == FIN) {
                        fines++;
                    } else {
                        empaquetadas++;
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Monta la cadena. */
    public static void main(String[] args) throws InterruptedException {
        Mesa cortadas = new Mesa();
        Mesa pintadas = new Mesa();
        Pintor p1 = new Pintor(cortadas, pintadas);
        Pintor p2 = new Pintor(cortadas, pintadas);
        Empaquetador e = new Empaquetador(pintadas);
        ejecutar(List.of(new Cortador(cortadas), p1, p2, e));
        System.out.println("Pintor 1: " + p1.pintadas + ", pintor 2: " + p2.pintadas);
        System.out.println("Empaquetadas: " + e.empaquetadas + " (esperado 20)");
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
