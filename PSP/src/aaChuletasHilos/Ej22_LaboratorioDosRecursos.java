package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ENUNCIADO
 *
 * Un laboratorio tiene 3 ordenadores y 2 impresoras. Hay 15 estudiantes: unos solo
 * necesitan ordenador, otros solo impresora y otros ambos a la vez. Cada uno hace 3 usos
 * (30 a 80 ms). Evita el interbloqueo e indica los usos totales.
 *
 * CLAVES: varios recursos: pedirlos SIEMPRE en el mismo orden para que no haya
 * interbloqueo.
 */
public class Ej22_LaboratorioDosRecursos {

    /** Recursos compartidos. */
    static class Laboratorio {
        private final Semaphore ordenadores = new Semaphore(3, true);
        private final Semaphore impresoras = new Semaphore(2, true);
        final AtomicInteger usos = new AtomicInteger();

        /** Pide lo que necesite, en orden fijo: ordenador y luego impresora. */
        void coger(boolean pc, boolean impresora) throws InterruptedException {
            if (pc) {
                ordenadores.acquire();
            }
            if (impresora) {
                impresoras.acquire();
            }
        }

        /** Devuelve lo que cogió y cuenta el uso. */
        void dejar(boolean pc, boolean impresora) {
            if (impresora) {
                impresoras.release();
            }
            if (pc) {
                ordenadores.release();
            }
            usos.incrementAndGet();
        }
    }

    /** HILO: un estudiante. */
    static class Estudiante implements Runnable {
        private final Laboratorio lab;
        private final int tipo;

        /** tipo 0: ordenador, 1: impresora, 2: ambos. */
        Estudiante(Laboratorio lab, int tipo) {
            this.lab = lab;
            this.tipo = tipo;
        }

        /** Usa el laboratorio 3 veces. */
        @Override
        public void run() {
            boolean pc = tipo != 1;
            boolean impresora = tipo != 0;
            try {
                for (int i = 0; i < 3; i++) {
                    dormir(10, 50);
                    lab.coger(pc, impresora);
                    dormir(30, 80);
                    lab.dejar(pc, impresora);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza los estudiantes. */
    public static void main(String[] args) throws InterruptedException {
        Laboratorio lab = new Laboratorio();
        List<Runnable> tareas = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            tareas.add(new Estudiante(lab, i % 3));
        }
        ejecutar(tareas);
        System.out.println("Usos: " + lab.usos + " (esperado 45)");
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
