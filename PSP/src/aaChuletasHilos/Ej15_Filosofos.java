package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * 5 filósofos se sientan en una mesa redonda con 5 tenedores. Cada uno alterna pensar y
 * comer; para comer necesita el tenedor de su izquierda y el de su derecha. Cada uno come
 * 10 veces. Evita el interbloqueo. Indica las comidas de cada uno.
 *
 * CLAVES: interbloqueo; se evita dejando sentarse a comer solo a 4 a la vez.
 */
public class Ej15_Filosofos {

    /** HILO: un filósofo. */
    static class Filosofo implements Runnable {
        private final Semaphore izquierdo;
        private final Semaphore derecho;
        private final Semaphore comedor;
        int comidas = 0;

        /** Recibe sus dos tenedores y el semáforo del comedor. */
        Filosofo(Semaphore izquierdo, Semaphore derecho, Semaphore comedor) {
            this.izquierdo = izquierdo;
            this.derecho = derecho;
            this.comedor = comedor;
        }

        /** Piensa y come 10 veces. */
        @Override
        public void run() {
            try {
                for (int i = 0; i < 10; i++) {
                    dormir(5, 20); // pensar
                    comer();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        /** Entra al comedor, coge los tenedores, come y los suelta al revés. */
        private void comer() throws InterruptedException {
            comedor.acquire();
            izquierdo.acquire();
            derecho.acquire();
            dormir(5, 20);
            comidas++;
            derecho.release();
            izquierdo.release();
            comedor.release();
        }
    }

    /** Prepara la mesa y lanza a los filósofos. */
    public static void main(String[] args) throws InterruptedException {
        Semaphore[] tenedores = new Semaphore[5];
        for (int i = 0; i < 5; i++) {
            tenedores[i] = new Semaphore(1);
        }
        Semaphore comedor = new Semaphore(4); // con 4 siempre alguien puede comer
        List<Filosofo> mesa = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            mesa.add(new Filosofo(tenedores[i], tenedores[(i + 1) % 5], comedor));
        }
        ejecutar(new ArrayList<>(mesa));
        mesa.forEach(f -> System.out.println("Comidas: " + f.comidas));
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
