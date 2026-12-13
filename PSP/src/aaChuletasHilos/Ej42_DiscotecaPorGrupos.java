package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Una discoteca tiene aforo para 10. Llegan 15 grupos de 1 a 4 personas. Entran
 * estrictamente en orden de llegada: un grupo pequeño no puede colarse aunque quepa. Cada
 * grupo está dentro de 50 a 150 ms. Comprueba que nunca se supera el aforo.
 *
 * CLAVES: tickets + cantidades: orden FIFO estricto.
 */
public class Ej42_DiscotecaPorGrupos {

    /** MONITOR: la puerta. */
    static class Puerta {
        private int dentro = 0;
        private int dados = 0;
        private int turno = 0;
        int maximo = 0;

        /** Coge número y espera su turno y sitio. */
        synchronized void entrar(int personas) throws InterruptedException {
            int numero = dados++;
            while (numero != turno || dentro + personas > 10) {
                wait();
            }
            turno++;
            dentro += personas;
            maximo = Math.max(maximo, dentro);
            notifyAll(); // el siguiente quizá ya quepa
        }

        /** El grupo se marcha. */
        synchronized void salir(int personas) {
            dentro -= personas;
            notifyAll();
        }
    }

    /** HILO: un grupo. */
    static class Grupo implements Runnable {
        private final Puerta p;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Grupo(Puerta p) {
            this.p = p;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                int personas = ThreadLocalRandom.current().nextInt(1, 5);
                dormir(0, 200);
                p.entrar(personas);
                dormir(50, 150);
                p.salir(personas);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza los grupos. */
    public static void main(String[] args) throws InterruptedException {
        Puerta p = new Puerta();
        List<Runnable> tareas = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            tareas.add(new Grupo(p));
        }
        ejecutar(tareas);
        System.out.println("Máximo dentro: " + p.maximo + " (nunca más de 10)");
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
