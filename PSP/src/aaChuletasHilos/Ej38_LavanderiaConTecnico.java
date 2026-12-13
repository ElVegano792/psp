package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Una lavandería tiene 3 lavadoras. 18 clientes lavan una vez (40 a 80 ms). Cada 4 lavados
 * una lavadora se estropea y no puede usarse hasta que un técnico la repare (100 ms). El
 * técnico se va cuando todos los clientes han terminado. Indica las reparaciones.
 *
 * CLAVES: recurso que cambia de estado y un hilo de mantenimiento.
 */
public class Ej38_LavanderiaConTecnico {

    /** MONITOR: las lavadoras. */
    static class Lavanderia {
        private final boolean[] ocupada = new boolean[3];
        private final int[] usos = new int[3];
        private int clientes = 18;
        int reparaciones = 0;

        /** El cliente espera una lavadora libre y sana. */
        synchronized int coger() throws InterruptedException {
            while (true) {
                for (int i = 0; i < 3; i++) {
                    if (!ocupada[i] && usos[i] < 4) {
                        ocupada[i] = true;
                        return i;
                    }
                }
                wait();
            }
        }

        /** El cliente la suelta. */
        synchronized void soltar(int i) {
            ocupada[i] = false;
            usos[i]++;
            clientes--;
            notifyAll();
        }

        /** El técnico espera una avería; -1 si ya no hay clientes. */
        synchronized int esperarAveria() throws InterruptedException {
            while (clientes > 0) {
                for (int i = 0; i < 3; i++) {
                    if (usos[i] == 4) {
                        return i;
                    }
                }
                wait();
            }
            return -1;
        }

        /** Deja la lavadora como nueva. */
        synchronized void reparada(int i) {
            usos[i] = 0;
            reparaciones++;
            notifyAll();
        }
    }

    /** HILO: un cliente. */
    static class Cliente implements Runnable {
        private final Lavanderia l;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Cliente(Lavanderia l) {
            this.l = l;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                dormir(0, 200);
                int i = l.coger();
                dormir(40, 80);
                l.soltar(i);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: el técnico. */
    static class Tecnico implements Runnable {
        private final Lavanderia l;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Tecnico(Lavanderia l) {
            this.l = l;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                int i;
                while ((i = l.esperarAveria()) != -1) {
                    Thread.sleep(100);
                    l.reparada(i);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza la lavandería. */
    public static void main(String[] args) throws InterruptedException {
        Lavanderia l = new Lavanderia();
        List<Runnable> tareas = new ArrayList<>(List.of(new Tecnico(l)));
        for (int i = 0; i < 18; i++) {
            tareas.add(new Cliente(l));
        }
        ejecutar(tareas);
        System.out.println("Reparaciones: " + l.reparaciones);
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
