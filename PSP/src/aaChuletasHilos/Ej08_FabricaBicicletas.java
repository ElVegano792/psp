package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Una fábrica monta 10 bicicletas. Dos operarios fabrican ruedas (10 cada uno) y otro
 * fabrica 10 cuadros. En el almacén caben 6 ruedas y 3 cuadros. Dos montadores necesitan 2
 * ruedas y 1 cuadro a la vez para montar cada bicicleta (50 a 100 ms). Indica cuántas
 * bicicletas monta cada uno.
 *
 * CLAVES: monitor con varios tipos de pieza; coger todo A LA VEZ evita interbloqueos.
 */
public class Ej08_FabricaBicicletas {

    /** MONITOR: el almacén de piezas. */
    static class Almacen {
        private int ruedas = 0;
        private int cuadros = 0;
        private int bicisPendientes = 10;

        /** Guarda una rueda cuando haya sitio. */
        synchronized void ponerRueda() throws InterruptedException {
            while (ruedas == 6) {
                wait();
            }
            ruedas++;
            notifyAll();
        }

        /** Guarda un cuadro cuando haya sitio. */
        synchronized void ponerCuadro() throws InterruptedException {
            while (cuadros == 3) {
                wait();
            }
            cuadros++;
            notifyAll();
        }

        /** Coge 2 ruedas y 1 cuadro de golpe. Devuelve false si no quedan bicis. */
        synchronized boolean cogerPiezas() throws InterruptedException {
            while (bicisPendientes > 0 && (ruedas < 2 || cuadros < 1)) {
                wait();
            }
            if (bicisPendientes == 0) {
                return false;
            }
            ruedas -= 2;
            cuadros--;
            bicisPendientes--;
            notifyAll();
            return true;
        }
    }

    /** HILO productor de ruedas o de cuadros. */
    static class Fabricante implements Runnable {
        private final Almacen almacen;
        private final boolean deRuedas;

        /** Recibe el almacén y qué pieza fabrica. */
        Fabricante(Almacen almacen, boolean deRuedas) {
            this.almacen = almacen;
            this.deRuedas = deRuedas;
        }

        /** Fabrica 10 piezas. */
        @Override
        public void run() {
            try {
                for (int i = 0; i < 10; i++) {
                    dormir(10, 50);
                    if (deRuedas) {
                        almacen.ponerRueda();
                    } else {
                        almacen.ponerCuadro();
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO consumidor: monta bicicletas. */
    static class Montador implements Runnable {
        private final Almacen almacen;
        int bicis = 0;

        /** Recibe el almacén. */
        Montador(Almacen almacen) {
            this.almacen = almacen;
        }

        /** Monta mientras queden bicis pendientes. */
        @Override
        public void run() {
            try {
                while (almacen.cogerPiezas()) {
                    dormir(50, 100);
                    bicis++;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza la fábrica. */
    public static void main(String[] args) throws InterruptedException {
        Almacen a = new Almacen();
        Montador m1 = new Montador(a);
        Montador m2 = new Montador(a);
        ejecutar(List.of(new Fabricante(a, true), new Fabricante(a, true), new Fabricante(a, false), m1, m2));
        System.out.println("Montador 1: " + m1.bicis + ", montador 2: " + m2.bicis + " (suman 10)");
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
