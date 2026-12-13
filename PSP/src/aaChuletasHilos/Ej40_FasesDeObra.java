package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * 6 obreros construyen en 4 fases. Cada obrero tarda un tiempo distinto en su parte (20 a
 * 100 ms) y nadie puede empezar una fase hasta que los 6 han terminado la anterior.
 *
 * CLAVES: BARRERA REUTILIZABLE con monitor: se distingue cada ronda con un número de fase.
 */
public class Ej40_FasesDeObra {

    /** MONITOR: la barrera. */
    static class Barrera {
        private int llegados = 0;
        int fase = 0;

        /** Espera hasta que lleguen los 6. */
        synchronized void esperar() throws InterruptedException {
            int miFase = fase;
            if (++llegados == 6) {
                llegados = 0;
                fase++;
                System.out.println("--- Fase " + fase + " completada ---");
                notifyAll();
                return;
            }
            while (fase == miFase) {
                wait();
            }
        }
    }

    /** HILO: un obrero. */
    static class Obrero implements Runnable {
        private final Barrera b;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Obrero(Barrera b) {
            this.b = b;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                for (int f = 0; f < 4; f++) {
                    dormir(20, 100);
                    b.esperar();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza la obra. */
    public static void main(String[] args) throws InterruptedException {
        Barrera b = new Barrera();
        List<Runnable> tareas = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            tareas.add(new Obrero(b));
        }
        ejecutar(tareas);
        System.out.println("Fases: " + b.fase + " (esperado 4)");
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
