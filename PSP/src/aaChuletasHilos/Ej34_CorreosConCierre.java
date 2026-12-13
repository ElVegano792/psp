package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ENUNCIADO
 *
 * Una oficina de correos tiene 2 ventanillas y abre durante 2 segundos. Llega un cliente
 * cada 30 a 80 ms. Cada atención dura de 80 a 160 ms. Al cerrar no entran más clientes, y
 * los que estaban en la cola se marchan sin ser atendidos. Indica atendidos y no
 * atendidos.
 *
 * CLAVES: final por tiempo con semáforos: marca volatile que se comprueba al conseguir
 * permiso.
 */
public class Ej34_CorreosConCierre {

    /** Recurso compartido. */
    static class Oficina {
        final Semaphore ventanillas = new Semaphore(2, true);
        volatile boolean cerrada = false;
        final AtomicInteger llegados = new AtomicInteger();
        final AtomicInteger atendidos = new AtomicInteger();
        final AtomicInteger rechazados = new AtomicInteger();
    }

    /** HILO: un cliente. */
    static class Cliente implements Runnable {
        private final Oficina oficina;

        /** Recibe la oficina. */
        Cliente(Oficina oficina) {
            this.oficina = oficina;
        }

        /** Hace cola y es atendido si aún está abierto. */
        @Override
        public void run() {
            try {
                oficina.ventanillas.acquire();
                try {
                    if (oficina.cerrada) {
                        oficina.rechazados.incrementAndGet();
                    } else {
                        dormir(80, 160);
                        oficina.atendidos.incrementAndGet();
                    }
                } finally {
                    oficina.ventanillas.release(); // así la cola se vacía sola
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Abre la oficina, genera clientes y cierra. */
    public static void main(String[] args) throws InterruptedException {
        Oficina o = new Oficina();
        ExecutorService pool = Executors.newCachedThreadPool();
        long cierre = System.currentTimeMillis() + 2000;
        while (System.currentTimeMillis() < cierre) {
            dormir(30, 80);
            o.llegados.incrementAndGet();
            pool.execute(new Cliente(o));
        }
        o.cerrada = true;
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        System.out.println("Llegan " + o.llegados + ", atendidos " + o.atendidos + ", no atendidos " + o.rechazados);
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
