package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Un peaje tiene 3 cabinas. Pasan 30 vehículos: los coches pagan 5 euros y los camiones
 * 12. Cada vehículo usa una cabina libre de 30 a 80 ms. Indica la recaudación de cada
 * cabina y la total.
 *
 * CLAVES: semáforo para contar cabinas + mutex para saber CUÁL está libre.
 */
public class Ej32_Peaje {

    /** Recurso compartido. */
    static class Peaje {
        private final Semaphore libres = new Semaphore(3, true);
        private final Semaphore mutex = new Semaphore(1);
        private final boolean[] ocupada = new boolean[3];
        final int[] caja = new int[3];

        /** Ocupa una cabina libre y devuelve su número. */
        int entrar() throws InterruptedException {
            libres.acquire();
            mutex.acquire();
            int i = 0;
            while (ocupada[i]) {
                i++;
            }
            ocupada[i] = true;
            mutex.release();
            return i;
        }

        /** Cobra y libera la cabina. */
        void salir(int cabina, int importe) throws InterruptedException {
            mutex.acquire();
            caja[cabina] += importe;
            ocupada[cabina] = false;
            mutex.release();
            libres.release();
        }
    }

    /** HILO: un vehículo. */
    static class Vehiculo implements Runnable {
        private final Peaje peaje;
        private final int importe;

        /** Recibe el peaje y lo que paga. */
        Vehiculo(Peaje peaje, int importe) {
            this.peaje = peaje;
            this.importe = importe;
        }

        /** Pasa por una cabina. */
        @Override
        public void run() {
            try {
                dormir(0, 200);
                int cabina = peaje.entrar();
                dormir(30, 80);
                peaje.salir(cabina, importe);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza el peaje. */
    public static void main(String[] args) throws InterruptedException {
        Peaje p = new Peaje();
        List<Runnable> tareas = new ArrayList<>();
        for (int i = 0; i < 30; i++) {
            tareas.add(new Vehiculo(p, i % 3 == 0 ? 12 : 5));
        }
        ejecutar(tareas);
        System.out.println("Cajas: " + Arrays.toString(p.caja));
        System.out.println("Total: " + Arrays.stream(p.caja).sum() + " (esperado 220)");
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
