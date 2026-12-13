package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Una gasolinera tiene 3 surtidores. Llegan 12 coches y 3 ambulancias. Cada vehículo ocupa
 * un surtidor libre entre 100 y 200 ms. Si no hay surtidor, espera. Las ambulancias tienen
 * prioridad: mientras haya una esperando, ningún coche puede ocupar un surtidor. Indica
 * cuántos vehículos ha atendido cada surtidor.
 *
 * CLAVES: monitor con prioridad usando un contador de 'urgentes esperando'.
 */
public class Ej02_GasolineraUrgencias {

    /** MONITOR: reparte los surtidores. */
    static class Gasolinera {
        private final boolean[] ocupado = new boolean[3];
        final int[] atendidos = new int[3];
        private int urgentesEsperando = 0;

        /** Espera un surtidor libre (respetando la prioridad) y devuelve su número. */
        synchronized int entrar(boolean urgente) throws InterruptedException {
            if (urgente) {
                urgentesEsperando++;
            }
            while (libre() == -1 || (!urgente && urgentesEsperando > 0)) {
                wait();
            }
            if (urgente) {
                urgentesEsperando--;
                notifyAll(); // quizá los coches ya puedan entrar en otro surtidor
            }
            int s = libre();
            ocupado[s] = true;
            atendidos[s]++;
            return s;
        }

        /** Libera el surtidor y avisa. */
        synchronized void salir(int s) {
            ocupado[s] = false;
            notifyAll();
        }

        /** Devuelve un surtidor libre o -1. */
        private int libre() {
            for (int i = 0; i < ocupado.length; i++) {
                if (!ocupado[i]) {
                    return i;
                }
            }
            return -1;
        }
    }

    /** HILO: coche o ambulancia. */
    static class Vehiculo implements Runnable {
        private final Gasolinera gasolinera;
        private final String nombre;
        private final boolean urgente;

        /** Recibe la gasolinera, el nombre y si tiene prioridad. */
        Vehiculo(Gasolinera gasolinera, String nombre, boolean urgente) {
            this.gasolinera = gasolinera;
            this.nombre = nombre;
            this.urgente = urgente;
        }

        /** Llega, reposta y se va. */
        @Override
        public void run() {
            try {
                dormir(0, 300);
                int s = gasolinera.entrar(urgente);
                System.out.println(nombre + " reposta en surtidor " + (s + 1));
                dormir(100, 200);
                gasolinera.salir(s);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza los vehículos y muestra el resumen. */
    public static void main(String[] args) throws InterruptedException {
        Gasolinera g = new Gasolinera();
        List<Runnable> tareas = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            tareas.add(new Vehiculo(g, "Coche " + i, false));
        }
        for (int i = 1; i <= 3; i++) {
            tareas.add(new Vehiculo(g, "AMBULANCIA " + i, true));
        }
        ejecutar(tareas);
        System.out.println("Atendidos por surtidor: " + Arrays.toString(g.atendidos));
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
