package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * 15 clientes hacen un pedido cada uno en una hamburguesería y esperan hasta que está
 * listo. Solo caben 5 pedidos pendientes en la comanda. 2 cocineros preparan los pedidos
 * (50 a 100 ms) en orden de llegada y terminan cuando no queda ninguno por llegar. Indica
 * cuántos pedidos hace cada cocinero.
 *
 * CLAVES: monitor con ida y vuelta: el cliente deja un encargo y espera SU resultado.
 */
public class Ej25_HamburgueseriaPedidos {

    /** MONITOR: la comanda. */
    static class Comanda {
        private final Queue<Integer> pendientes = new ArrayDeque<>();
        private final Set<Integer> listos = new HashSet<>();
        private int porLlegar = 15;

        /** El cliente deja su pedido y espera a que esté listo. */
        synchronized void pedirYEsperar(int id) throws InterruptedException {
            while (pendientes.size() == 5) {
                wait();
            }
            pendientes.add(id);
            porLlegar--;
            notifyAll();
            while (!listos.contains(id)) {
                wait();
            }
        }

        /** El cocinero coge un pedido. Devuelve null si ya no habrá más. */
        synchronized Integer coger() throws InterruptedException {
            while (pendientes.isEmpty() && porLlegar > 0) {
                wait();
            }
            Integer id = pendientes.poll();
            notifyAll(); // hay hueco en la comanda
            return id;
        }

        /** El cocinero entrega el pedido. */
        synchronized void entregar(int id) {
            listos.add(id);
            notifyAll();
        }
    }

    /** HILO: un cliente. */
    static class Cliente implements Runnable {
        private final Comanda comanda;
        private final int id;

        /** Recibe la comanda y su número. */
        Cliente(Comanda comanda, int id) {
            this.comanda = comanda;
            this.id = id;
        }

        /** Pide y espera. */
        @Override
        public void run() {
            try {
                dormir(0, 300);
                comanda.pedirYEsperar(id);
                System.out.println("Cliente " + id + " recibe su pedido");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: un cocinero. */
    static class Cocinero implements Runnable {
        private final Comanda comanda;
        int hechos = 0;

        /** Recibe la comanda. */
        Cocinero(Comanda comanda) {
            this.comanda = comanda;
        }

        /** Cocina hasta que no queden pedidos. */
        @Override
        public void run() {
            try {
                Integer id;
                while ((id = comanda.coger()) != null) {
                    dormir(50, 100);
                    comanda.entregar(id);
                    hechos++;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza cocineros y clientes. */
    public static void main(String[] args) throws InterruptedException {
        Comanda comanda = new Comanda();
        Cocinero c1 = new Cocinero(comanda);
        Cocinero c2 = new Cocinero(comanda);
        List<Runnable> tareas = new ArrayList<>(List.of(c1, c2));
        for (int i = 1; i <= 15; i++) {
            tareas.add(new Cliente(comanda, i));
        }
        ejecutar(tareas);
        System.out.println("Cocinero 1: " + c1.hechos + ", cocinero 2: " + c2.hechos + " (suman 15)");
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
