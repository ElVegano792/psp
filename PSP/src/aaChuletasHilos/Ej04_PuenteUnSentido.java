package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Un puente estrecho solo permite circular en un sentido a la vez y soporta 3 coches como
 * máximo. Hay 8 coches en el lado norte y 8 en el sur; cada uno cruza 3 veces en su
 * sentido (cruzar tarda de 30 a 70 ms). Para evitar la inanición, tras 4 entradas seguidas
 * en un sentido, si hay coches esperando en el contrario no entran más del mismo. Muestra
 * los cruces por sentido.
 *
 * CLAVES: monitor con estado (sentido actual), aforo y alternancia justa.
 */
public class Ej04_PuenteUnSentido {

    /** MONITOR: el puente. El sentido es 0 (norte) o 1 (sur). */
    static class Puente {
        private int dentro = 0;
        private int sentido = 0;
        private int seguidos = 0;
        private final int[] esperando = new int[2];
        final int[] cruces = new int[2];

        /** Espera hasta poder entrar en el sentido indicado. */
        synchronized void entrar(int s) throws InterruptedException {
            esperando[s]++;
            while (!puedeEntrar(s)) {
                wait();
            }
            esperando[s]--;
            if (s != sentido) {
                sentido = s;
                seguidos = 0;
            }
            dentro++;
            seguidos++;
            cruces[s]++;
            System.out.println("Entra " + nombre(s) + " (dentro: " + dentro + ")");
            notifyAll();
        }

        /** Comprueba aforo, sentido y turno. */
        private boolean puedeEntrar(int s) {
            if (dentro == 3 || (dentro > 0 && s != sentido)) {
                return false;
            }
            boolean debeCeder = s == sentido && seguidos >= 4 && esperando[1 - s] > 0;
            return !debeCeder;
        }

        /** Un coche sale del puente. */
        synchronized void salir() {
            dentro--;
            notifyAll();
        }

        /** Nombre del sentido. */
        private String nombre(int s) {
            return s == 0 ? "NORTE" : "SUR";
        }
    }

    /** HILO: un coche. */
    static class Coche implements Runnable {
        private final Puente puente;
        private final int sentido;

        /** Recibe el puente y su sentido. */
        Coche(Puente puente, int sentido) {
            this.puente = puente;
            this.sentido = sentido;
        }

        /** Cruza 3 veces. */
        @Override
        public void run() {
            try {
                for (int i = 0; i < 3; i++) {
                    dormir(10, 80);
                    puente.entrar(sentido);
                    dormir(30, 70);
                    puente.salir();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza los coches y muestra el resumen. */
    public static void main(String[] args) throws InterruptedException {
        Puente puente = new Puente();
        List<Runnable> tareas = new ArrayList<>();
        for (int i = 0; i < 16; i++) {
            tareas.add(new Coche(puente, i % 2));
        }
        ejecutar(tareas);
        System.out.println("Cruces [norte, sur]: " + Arrays.toString(puente.cruces) + " (esperado [24, 24])");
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
