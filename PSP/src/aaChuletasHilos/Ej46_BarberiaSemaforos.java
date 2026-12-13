package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ENUNCIADO
 *
 * Un barbero atiende una barbería con 3 sillas de espera. Llegan 15 clientes; si no hay
 * silla se van. El cliente espera a que terminen de cortarle el pelo. El barbero duerme si
 * no hay nadie y cierra cuando ya no llegarán más. Hazlo con semáforos.
 *
 * CLAVES: la barbería del Ej05 resuelta con semáforos.
 */
public class Ej46_BarberiaSemaforos {

    /** La barbería. */
    static class Barberia {
        final Semaphore sillas = new Semaphore(3);
        final Semaphore clientes = new Semaphore(0);
        final Semaphore terminado = new Semaphore(0, true);
        final AtomicInteger porLlegar = new AtomicInteger(15);
        final AtomicInteger sentados = new AtomicInteger();
        int cortes = 0;
        final AtomicInteger perdidos = new AtomicInteger();
    }

    /** HILO: un cliente. */
    static class Cliente implements Runnable {
        private final Barberia b;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Cliente(Barberia b) {
            this.b = b;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                dormir(0, 600);
                if (b.sillas.tryAcquire()) {
                    b.sentados.incrementAndGet();
                    b.porLlegar.decrementAndGet();
                    b.clientes.release();
                    b.terminado.acquire();
                } else {
                    b.perdidos.incrementAndGet();
                    b.porLlegar.decrementAndGet();
                    b.clientes.release(); // despierta al barbero para que revise el fin
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: el barbero. */
    static class Barbero implements Runnable {
        private final Barberia b;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Barbero(Barberia b) {
            this.b = b;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                while (b.porLlegar.get() > 0 || b.sentados.get() > 0) {
                    b.clientes.acquire();
                    if (b.sentados.get() > 0) {
                        b.sentados.decrementAndGet();
                        b.sillas.release();
                        dormir(30, 80);
                        b.cortes++;
                        b.terminado.release();
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza la barbería. */
    public static void main(String[] args) throws InterruptedException {
        Barberia b = new Barberia();
        List<Runnable> tareas = new ArrayList<>(List.of(new Barbero(b)));
        for (int i = 0; i < 15; i++) {
            tareas.add(new Cliente(b));
        }
        ejecutar(tareas);
        System.out.println("Cortes: " + b.cortes + ", perdidos: " + b.perdidos + " (suman 15)");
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
