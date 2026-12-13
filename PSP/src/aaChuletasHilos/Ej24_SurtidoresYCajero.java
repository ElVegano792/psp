package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Una estación tiene 3 surtidores y un único cajero. 12 clientes repostan (50 a 150 ms) y
 * después pagan: se ponen en la cola del cajero y no liberan el surtidor hasta que este
 * les cobra (30 ms). El cajero termina tras atender a todos. Indica la recaudación.
 *
 * CLAVES: 'cita' entre hilos: el cliente avisa al cajero y espera SU respuesta.
 */
public class Ej24_SurtidoresYCajero {

    /** HILO: un cliente, con su propio semáforo de 'ya he cobrado'. */
    static class Cliente implements Runnable {
        private final Estacion estacion;
        final Semaphore cobrado = new Semaphore(0);
        final int importe = ThreadLocalRandom.current().nextInt(20, 71);

        /** Recibe la estación. */
        Cliente(Estacion estacion) {
            this.estacion = estacion;
        }

        /** Reposta, paga y se va. */
        @Override
        public void run() {
            try {
                estacion.surtidores.acquire();
                dormir(50, 150);
                estacion.pedirCobro(this);
                cobrado.acquire();
                estacion.surtidores.release();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Recurso compartido. */
    static class Estacion {
        final Semaphore surtidores = new Semaphore(3, true);
        private final Semaphore hayCliente = new Semaphore(0);
        private final Semaphore mutex = new Semaphore(1);
        private final Queue<Cliente> cola = new ArrayDeque<>();

        /** El cliente se apunta y avisa al cajero. */
        void pedirCobro(Cliente c) throws InterruptedException {
            mutex.acquire();
            cola.add(c);
            mutex.release();
            hayCliente.release();
        }

        /** El cajero espera y saca al siguiente. */
        Cliente siguiente() throws InterruptedException {
            hayCliente.acquire();
            mutex.acquire();
            Cliente c = cola.remove();
            mutex.release();
            return c;
        }
    }

    /** HILO: el cajero. */
    static class Cajero implements Runnable {
        private final Estacion estacion;
        int caja = 0;

        /** Recibe la estación. */
        Cajero(Estacion estacion) {
            this.estacion = estacion;
        }

        /** Cobra a los 12 clientes. */
        @Override
        public void run() {
            try {
                for (int i = 0; i < 12; i++) {
                    Cliente c = estacion.siguiente();
                    Thread.sleep(30);
                    caja += c.importe;
                    c.cobrado.release();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza la estación y comprueba la caja. */
    public static void main(String[] args) throws InterruptedException {
        Estacion e = new Estacion();
        Cajero cajero = new Cajero(e);
        List<Runnable> tareas = new ArrayList<>(List.of(cajero));
        int esperado = 0;
        for (int i = 0; i < 12; i++) {
            Cliente c = new Cliente(e);
            esperado += c.importe;
            tareas.add(c);
        }
        ejecutar(tareas);
        System.out.println("Recaudado: " + cajero.caja + " (esperado " + esperado + ")");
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
