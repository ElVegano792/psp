package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * En una pescadería, 20 clientes cogen un número al llegar. 2 dependientes llaman a los
 * clientes estrictamente por orden de número y cada atención dura de 30 a 80 ms. El
 * cliente espera hasta que ha sido atendido. Los dependientes terminan tras el cliente 20.
 *
 * CLAVES: orden de llegada garantizado con TICKETS.
 */
public class Ej29_PescaderiaConNumero {

    /** MONITOR: el expendedor de números. */
    static class Turnos {
        private int emitidos = 0;
        private int llamados = 0;
        private final boolean[] atendido = new boolean[20];

        /** El cliente coge número y espera a ser atendido. */
        synchronized void cogerYEsperar() throws InterruptedException {
            int numero = emitidos++;
            notifyAll();
            while (!atendido[numero]) {
                wait();
            }
        }

        /** Devuelve el siguiente número a atender, o -1 si no quedan. */
        synchronized int llamar() throws InterruptedException {
            while (llamados < 20 && llamados == emitidos) {
                wait();
            }
            return llamados < 20 ? llamados++ : -1;
        }

        /** Marca al cliente como atendido. */
        synchronized void terminar(int numero) {
            atendido[numero] = true;
            notifyAll();
        }
    }

    /** HILO: un cliente. */
    static class Cliente implements Runnable {
        private final Turnos turnos;

        /** Recibe el expendedor. */
        Cliente(Turnos turnos) {
            this.turnos = turnos;
        }

        /** Llega y espera. */
        @Override
        public void run() {
            try {
                dormir(0, 200);
                turnos.cogerYEsperar();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: un dependiente. */
    static class Dependiente implements Runnable {
        private final Turnos turnos;
        int atendidos = 0;

        /** Recibe el expendedor. */
        Dependiente(Turnos turnos) {
            this.turnos = turnos;
        }

        /** Atiende por orden. */
        @Override
        public void run() {
            try {
                int n;
                while ((n = turnos.llamar()) != -1) {
                    System.out.println("Atendiendo el número " + (n + 1));
                    dormir(30, 80);
                    turnos.terminar(n);
                    atendidos++;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza la pescadería. */
    public static void main(String[] args) throws InterruptedException {
        Turnos t = new Turnos();
        Dependiente d1 = new Dependiente(t);
        Dependiente d2 = new Dependiente(t);
        List<Runnable> tareas = new ArrayList<>(List.of(d1, d2));
        for (int i = 0; i < 20; i++) {
            tareas.add(new Cliente(t));
        }
        ejecutar(tareas);
        System.out.println("Atendidos: " + (d1.atendidos + d2.atendidos));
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
