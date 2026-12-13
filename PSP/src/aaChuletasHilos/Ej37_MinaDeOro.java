package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * 5 mineros sacan 6 sacos de mineral cada uno (20 a 60 ms) y los dejan en un almacén donde
 * caben 8. Un horno necesita 3 sacos de golpe para fundir un lingote (80 ms). Cuando los
 * mineros acaben y no queden 3 sacos, el horno se apaga. Indica lingotes y sacos
 * sobrantes.
 *
 * CLAVES: el consumidor coge VARIOS elementos a la vez.
 */
public class Ej37_MinaDeOro {

    /** MONITOR: el almacén. */
    static class Almacen {
        int sacos = 0;
        private int mineros = 5;

        /** Deja un saco. */
        synchronized void dejar() throws InterruptedException {
            while (sacos == 8) {
                wait();
            }
            sacos++;
            notifyAll();
        }

        /** Saca 3 sacos; false si ya no se juntarán. */
        synchronized boolean sacarTres() throws InterruptedException {
            while (sacos < 3 && mineros > 0) {
                wait();
            }
            if (sacos < 3) {
                return false;
            }
            sacos -= 3;
            notifyAll();
            return true;
        }

        /** Un minero termina. */
        synchronized void salir() {
            mineros--;
            notifyAll();
        }
    }

    /** HILO: un minero. */
    static class Minero implements Runnable {
        private final Almacen a;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Minero(Almacen a) {
            this.a = a;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                for (int i = 0; i < 6; i++) {
                    dormir(20, 60);
                    a.dejar();
                }
                a.salir();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: el horno. */
    static class Horno implements Runnable {
        private final Almacen a;
        int lingotes = 0;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Horno(Almacen a) {
            this.a = a;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                while (a.sacarTres()) {
                    Thread.sleep(80);
                    lingotes++;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza la mina. */
    public static void main(String[] args) throws InterruptedException {
        Almacen a = new Almacen();
        Horno horno = new Horno(a);
        List<Runnable> tareas = new ArrayList<>(List.of(horno));
        for (int i = 0; i < 5; i++) {
            tareas.add(new Minero(a));
        }
        ejecutar(tareas);
        System.out.println("Lingotes: " + horno.lingotes + ", sobran " + a.sacos + " (10 y 0)");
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
