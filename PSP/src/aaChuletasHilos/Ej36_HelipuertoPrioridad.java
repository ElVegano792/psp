package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Un helipuerto tiene una sola pista. Aterrizan 8 helicópteros de transporte y 4
 * sanitarios (50 a 100 ms en la pista). Cuando la pista queda libre, pasa antes un
 * sanitario que esté esperando. Resuélvelo solo con semáforos. Muestra el orden de
 * aterrizaje.
 *
 * CLAVES: PRIORIDAD CON SEMÁFOROS: el que sale cede la pista directamente ('pasar el
 * testigo').
 */
public class Ej36_HelipuertoPrioridad {

    /** La pista: un mutex y una cola (semáforo a 0) por tipo. */
    static class Pista {
        private final Semaphore mutex = new Semaphore(1);
        private final Semaphore colaSanitarios = new Semaphore(0);
        private final Semaphore colaTransporte = new Semaphore(0);
        private boolean ocupada = false;
        private int sanitariosEsperando = 0;
        private int transporteEsperando = 0;
        final List<String> orden = new ArrayList<>();

        /** Ocupa la pista o hace cola. */
        void entrar(boolean sanitario) throws InterruptedException {
            mutex.acquire();
            if (!ocupada) {
                ocupada = true;
                mutex.release();
                return;
            }
            if (sanitario) {
                sanitariosEsperando++;
            } else {
                transporteEsperando++;
            }
            mutex.release(); // soltar SIEMPRE antes de esperar
            (sanitario ? colaSanitarios : colaTransporte).acquire();
        }

        /** Cede la pista al siguiente según la prioridad. */
        void salir(String nombre) throws InterruptedException {
            mutex.acquire();
            orden.add(nombre);
            if (sanitariosEsperando > 0) {
                sanitariosEsperando--;
                colaSanitarios.release(); // la pista sigue ocupada: ahora es suya
            } else if (transporteEsperando > 0) {
                transporteEsperando--;
                colaTransporte.release();
            } else {
                ocupada = false;
            }
            mutex.release();
        }
    }

    /** HILO: un helicóptero. */
    static class Helicoptero implements Runnable {
        private final Pista pista;
        private final String nombre;
        private final boolean sanitario;

        /** Recibe la pista, el nombre y su tipo. */
        Helicoptero(Pista pista, String nombre, boolean sanitario) {
            this.pista = pista;
            this.nombre = nombre;
            this.sanitario = sanitario;
        }

        /** Aterriza. */
        @Override
        public void run() {
            try {
                dormir(0, 300);
                pista.entrar(sanitario);
                dormir(50, 100);
                pista.salir(nombre);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza los helicópteros. */
    public static void main(String[] args) throws InterruptedException {
        Pista pista = new Pista();
        List<Runnable> tareas = new ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            tareas.add(new Helicoptero(pista, "T" + i, false));
        }
        for (int i = 1; i <= 4; i++) {
            tareas.add(new Helicoptero(pista, "SANITARIO" + i, true));
        }
        ejecutar(tareas);
        System.out.println("Orden: " + pista.orden);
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
