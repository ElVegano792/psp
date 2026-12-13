package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Una montaña rusa tiene un vagón de 4 plazas. 18 visitantes quieren montar una vez. El
 * vagón solo arranca cuando está lleno, salvo en el último viaje, en el que sale con los
 * que queden. El viaje dura 100 ms y los visitantes no bajan hasta que termina. Indica el
 * número de viajes y cuántos iban en cada uno.
 *
 * CLAVES: monitor para sincronizar en GRUPO: esperar a llenarse y esperar al fin del
 * viaje.
 */
public class Ej06_MontanaRusa {

    /** MONITOR: el vagón. */
    static class Vagon {
        private static final int PLAZAS = 4;
        private boolean abierto = false;
        private int aBordo = 0;
        private int viajes = 0;
        private int porSubir;

        /** Recibe cuántos visitantes van a subir en total. */
        Vagon(int visitantes) {
            porSubir = visitantes;
        }

        /** El visitante sube y se queda hasta que acaba su viaje. */
        synchronized void montar() throws InterruptedException {
            while (!abierto || aBordo == PLAZAS) {
                wait();
            }
            aBordo++;
            porSubir--;
            int miViaje = viajes + 1;
            notifyAll();
            while (viajes < miViaje) {
                wait();
            }
        }

        /** Abre las puertas y espera a llenarse. Devuelve pasajeros (0 = fin). */
        synchronized int cargar() throws InterruptedException {
            abierto = true;
            notifyAll();
            while (aBordo < PLAZAS && porSubir > 0) {
                wait();
            }
            abierto = false;
            return aBordo;
        }

        /** Termina el viaje y deja bajar a todos. */
        synchronized void descargar() {
            viajes++;
            aBordo = 0;
            notifyAll();
        }
    }

    /** HILO: el operario que mueve el vagón. */
    static class Operario implements Runnable {
        private final Vagon vagon;
        final List<Integer> historial = new ArrayList<>();

        /** Recibe el vagón. */
        Operario(Vagon vagon) {
            this.vagon = vagon;
        }

        /** Hace viajes hasta que no queden visitantes. */
        @Override
        public void run() {
            try {
                int n;
                while ((n = vagon.cargar()) > 0) {
                    historial.add(n);
                    System.out.println("Arranca el vagón con " + n);
                    Thread.sleep(100);
                    vagon.descargar();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: un visitante. */
    static class Visitante implements Runnable {
        private final Vagon vagon;

        /** Recibe el vagón. */
        Visitante(Vagon vagon) {
            this.vagon = vagon;
        }

        /** Llega y monta una vez. */
        @Override
        public void run() {
            try {
                dormir(0, 300);
                vagon.montar();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza operario y visitantes. */
    public static void main(String[] args) throws InterruptedException {
        Vagon vagon = new Vagon(18);
        Operario op = new Operario(vagon);
        List<Runnable> tareas = new ArrayList<>(List.of(op));
        for (int i = 0; i < 18; i++) {
            tareas.add(new Visitante(vagon));
        }
        ejecutar(tareas);
        System.out.println("Viajes: " + op.historial.size() + " -> " + op.historial);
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
