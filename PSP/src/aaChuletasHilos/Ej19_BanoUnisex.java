package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ENUNCIADO
 *
 * Un baño admite 3 personas, pero nunca hombres y mujeres a la vez. Llegan 10 hombres y 10
 * mujeres, cada uno una vez (40 a 90 ms dentro). Nadie debe sufrir inanición. Comprueba
 * que nunca se mezclan.
 *
 * CLAVES: patrón 'interruptor': el primero del grupo cierra al otro y el último lo abre;
 * torno contra inanición.
 */
public class Ej19_BanoUnisex {

    /** Interruptor: el grupo entero ocupa el baño con un único permiso. */
    static class Grupo {
        private final Semaphore mutex = new Semaphore(1);
        private int dentro = 0;

        /** El primero del grupo bloquea el baño. */
        void entrar(Semaphore vacio) throws InterruptedException {
            mutex.acquire();
            if (++dentro == 1) {
                vacio.acquire();
            }
            mutex.release();
        }

        /** El último del grupo lo libera. */
        void salir(Semaphore vacio) throws InterruptedException {
            mutex.acquire();
            if (--dentro == 0) {
                vacio.release();
            }
            mutex.release();
        }
    }

    /** Recurso compartido. */
    static class Bano {
        private final Semaphore torno = new Semaphore(1, true);
        private final Semaphore vacio = new Semaphore(1);
        private final Semaphore aforo = new Semaphore(3);
        private final Grupo[] grupos = {new Grupo(), new Grupo()};
        final AtomicInteger[] presentes = {new AtomicInteger(), new AtomicInteger()};
        volatile boolean mezclados = false;

        /** Entra una persona del sexo s (0 hombre, 1 mujer). */
        void entrar(int s) throws InterruptedException {
            torno.acquire(); // si el otro sexo espera aquí, los siguientes hacen cola detrás
            grupos[s].entrar(vacio);
            torno.release();
            aforo.acquire();
            presentes[s].incrementAndGet();
            if (presentes[1 - s].get() > 0) {
                mezclados = true;
            }
        }

        /** Sale una persona. */
        void salir(int s) throws InterruptedException {
            presentes[s].decrementAndGet();
            aforo.release();
            grupos[s].salir(vacio);
        }
    }

    /** HILO: una persona. */
    static class Persona implements Runnable {
        private final Bano bano;
        private final int sexo;

        /** Recibe el baño y su sexo. */
        Persona(Bano bano, int sexo) {
            this.bano = bano;
            this.sexo = sexo;
        }

        /** Llega, usa el baño y sale. */
        @Override
        public void run() {
            try {
                dormir(0, 300);
                bano.entrar(sexo);
                System.out.println("Entra " + (sexo == 0 ? "hombre" : "mujer"));
                dormir(40, 90);
                bano.salir(sexo);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza a las 20 personas. */
    public static void main(String[] args) throws InterruptedException {
        Bano b = new Bano();
        List<Runnable> tareas = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            tareas.add(new Persona(b, i % 2));
        }
        ejecutar(tareas);
        System.out.println("¿Se han mezclado?: " + b.mezclados);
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
