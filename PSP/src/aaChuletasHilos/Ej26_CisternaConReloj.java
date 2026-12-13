package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Una cisterna admite 1000 litros. 2 bombas añaden 100 litros cada 40 ms y 3 camiones
 * retiran 250 litros cada vez (tardan 150 ms en repartirlos). La simulación dura 3
 * segundos: un reloj avisa del final y todos deben parar, también los que estén esperando.
 * Comprueba que las cuentas cuadran.
 *
 * CLAVES: final por TIEMPO: el reloj pone una marca y hace notifyAll.
 */
public class Ej26_CisternaConReloj {

    /** MONITOR: la cisterna. */
    static class Cisterna {
        int litros = 0;
        int entrados = 0;
        int salidos = 0;
        private boolean cerrada = false;

        /** Añade litros si caben; devuelve false al cerrar. */
        synchronized boolean llenar(int cantidad) throws InterruptedException {
            while (!cerrada && litros + cantidad > 1000) {
                wait();
            }
            if (cerrada) {
                return false;
            }
            litros += cantidad;
            entrados += cantidad;
            notifyAll();
            return true;
        }

        /** Retira litros si los hay; devuelve false al cerrar. */
        synchronized boolean vaciar(int cantidad) throws InterruptedException {
            while (!cerrada && litros < cantidad) {
                wait();
            }
            if (cerrada) {
                return false;
            }
            litros -= cantidad;
            salidos += cantidad;
            notifyAll();
            return true;
        }

        /** Cierra y despierta a todos los que esperaban. */
        synchronized void cerrar() {
            cerrada = true;
            notifyAll();
        }
    }

    /** HILO: una bomba. */
    static class Bomba implements Runnable {
        private final Cisterna cisterna;

        /** Recibe la cisterna. */
        Bomba(Cisterna cisterna) {
            this.cisterna = cisterna;
        }

        /** Bombea hasta el cierre. */
        @Override
        public void run() {
            try {
                while (cisterna.llenar(100)) {
                    Thread.sleep(40);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: un camión. */
    static class Camion implements Runnable {
        private final Cisterna cisterna;
        int repartos = 0;

        /** Recibe la cisterna. */
        Camion(Cisterna cisterna) {
            this.cisterna = cisterna;
        }

        /** Reparte hasta el cierre. */
        @Override
        public void run() {
            try {
                while (cisterna.vaciar(250)) {
                    Thread.sleep(150);
                    repartos++;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: el reloj. */
    static class Reloj implements Runnable {
        private final Cisterna cisterna;

        /** Recibe la cisterna. */
        Reloj(Cisterna cisterna) {
            this.cisterna = cisterna;
        }

        /** Espera 3 segundos y cierra. */
        @Override
        public void run() {
            Thread.currentThread().setPriority(Thread.MAX_PRIORITY);
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                cisterna.cerrar();
            }
        }
    }

    /** Lanza la simulación. */
    public static void main(String[] args) throws InterruptedException {
        Cisterna c = new Cisterna();
        List<Camion> camiones = List.of(new Camion(c), new Camion(c), new Camion(c));
        List<Runnable> tareas = new ArrayList<>(camiones);
        tareas.addAll(List.of(new Bomba(c), new Bomba(c), new Reloj(c)));
        ejecutar(tareas);
        camiones.forEach(x -> System.out.println("Repartos: " + x.repartos));
        System.out.println("Cuadra: " + (c.entrados - c.salidos == c.litros));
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
