package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * En una biblioteca hay un catálogo que consultan 6 lectores (5 veces cada uno) y
 * actualizan 2 bibliotecarios (4 veces cada uno). Varios lectores pueden leer a la vez,
 * pero un bibliotecario necesita acceso exclusivo. Los bibliotecarios tienen prioridad: si
 * hay uno esperando, no entran nuevos lectores. Muestra la versión final del catálogo y el
 * máximo de lectores simultáneos.
 *
 * CLAVES: monitor, problema clásico de lectores-escritores con prioridad al escritor.
 */
public class Ej07_BibliotecaLectoresEscritores {

    /** MONITOR: controla el acceso al catálogo. */
    static class Catalogo {
        private int lectores = 0;
        private boolean escribiendo = false;
        private int escritoresEsperando = 0;
        int version = 0;
        int maximoLectores = 0;

        /** Entra un lector. */
        synchronized void empezarLectura() throws InterruptedException {
            while (escribiendo || escritoresEsperando > 0) {
                wait();
            }
            lectores++;
            maximoLectores = Math.max(maximoLectores, lectores);
        }

        /** Sale un lector; el último avisa a los escritores. */
        synchronized void finLectura() {
            if (--lectores == 0) {
                notifyAll();
            }
        }

        /** Entra un escritor en exclusiva. */
        synchronized void empezarEscritura() throws InterruptedException {
            escritoresEsperando++;
            while (escribiendo || lectores > 0) {
                wait();
            }
            escritoresEsperando--;
            escribiendo = true;
        }

        /** Publica la nueva versión y libera. */
        synchronized void finEscritura() {
            version++;
            escribiendo = false;
            notifyAll();
        }
    }

    /** HILO: un lector. */
    static class Lector implements Runnable {
        private final Catalogo catalogo;

        /** Recibe el catálogo. */
        Lector(Catalogo catalogo) {
            this.catalogo = catalogo;
        }

        /** Consulta 5 veces. */
        @Override
        public void run() {
            try {
                for (int i = 0; i < 5; i++) {
                    dormir(10, 60);
                    catalogo.empezarLectura();
                    System.out.println("Leo la versión " + catalogo.version);
                    dormir(20, 50);
                    catalogo.finLectura();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: un bibliotecario que escribe. */
    static class Escritor implements Runnable {
        private final Catalogo catalogo;

        /** Recibe el catálogo. */
        Escritor(Catalogo catalogo) {
            this.catalogo = catalogo;
        }

        /** Actualiza 4 veces. */
        @Override
        public void run() {
            try {
                for (int i = 0; i < 4; i++) {
                    dormir(40, 100);
                    catalogo.empezarEscritura();
                    System.out.println(">>> Escribiendo");
                    dormir(20, 50);
                    catalogo.finEscritura();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza lectores y escritores. */
    public static void main(String[] args) throws InterruptedException {
        Catalogo c = new Catalogo();
        List<Runnable> tareas = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            tareas.add(new Lector(c));
        }
        tareas.add(new Escritor(c));
        tareas.add(new Escritor(c));
        ejecutar(tareas);
        System.out.println("Versión final: " + c.version + " (esperado 8). Máx. lectores: " + c.maximoLectores);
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
