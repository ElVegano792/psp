package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * En una panadería trabajan 2 panaderos. Cada uno hornea 20 panes (20 a 60 ms por pan) y
 * los deja en una bandeja en la que caben 6. Hay 4 clientes que cogen panes de uno en uno
 * y tardan de 40 a 100 ms en volver. Si la bandeja está llena el panadero espera; si está
 * vacía esperan los clientes. Cuando no queden panes ni panaderos trabajando, los clientes
 * se van. Indica cuántos panes se ha llevado cada cliente.
 *
 * CLAVES: monitor, productor-consumidor básico, fin por 'no quedan productores'. APRENDE
 * ESTE PRIMERO.
 */
public class Ej01_Panaderia {

    /** MONITOR: la bandeja compartida. */
    static class Bandeja {
        private static final int CAPACIDAD = 6;
        private int panes = 0;
        private int panaderosActivos;

        /** Crea la bandeja sabiendo cuántos panaderos la llenan. */
        Bandeja(int panaderos) {
            panaderosActivos = panaderos;
        }

        /** El panadero espera si está llena y deja un pan. */
        synchronized void poner() throws InterruptedException {
            while (panes == CAPACIDAD) {
                wait();
            }
            panes++;
            notifyAll();
        }

        /** El cliente coge un pan. Devuelve false si ya no habrá más. */
        synchronized boolean coger() throws InterruptedException {
            while (panes == 0 && panaderosActivos > 0) {
                wait();
            }
            if (panes == 0) {
                return false;
            }
            panes--;
            notifyAll();
            return true;
        }

        /** Un panadero avisa de que ha terminado. */
        synchronized void panaderoTermina() {
            panaderosActivos--;
            notifyAll();
        }
    }

    /** HILO productor. */
    static class Panadero implements Runnable {
        private final Bandeja bandeja;

        /** Recibe la bandeja compartida. */
        Panadero(Bandeja bandeja) {
            this.bandeja = bandeja;
        }

        /** Hornea 20 panes. */
        @Override
        public void run() {
            try {
                for (int i = 0; i < 20; i++) {
                    dormir(20, 60);
                    bandeja.poner();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                bandeja.panaderoTermina();
            }
        }
    }

    /** HILO consumidor. */
    static class Cliente implements Runnable {
        private final Bandeja bandeja;
        int panes = 0;

        /** Recibe la bandeja compartida. */
        Cliente(Bandeja bandeja) {
            this.bandeja = bandeja;
        }

        /** Coge panes mientras los haya. */
        @Override
        public void run() {
            try {
                while (bandeja.coger()) {
                    panes++;
                    dormir(40, 100);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Crea los hilos, los ejecuta y muestra el resumen. */
    public static void main(String[] args) throws InterruptedException {
        Bandeja bandeja = new Bandeja(2);
        List<Cliente> clientes = new ArrayList<>();
        List<Runnable> tareas = new ArrayList<>(List.of(new Panadero(bandeja), new Panadero(bandeja)));
        for (int i = 0; i < 4; i++) {
            clientes.add(new Cliente(bandeja));
        }
        tareas.addAll(clientes);
        ejecutar(tareas);
        int total = 0;
        for (int i = 0; i < clientes.size(); i++) {
            System.out.println("Cliente " + (i + 1) + ": " + clientes.get(i).panes);
            total += clientes.get(i).panes;
        }
        System.out.println("Total: " + total + " (esperado 40)");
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
