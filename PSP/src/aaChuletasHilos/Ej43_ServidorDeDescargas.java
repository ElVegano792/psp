package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Un servidor dispone de 100 Mb de ancho de banda. Hay 6 usuarios gratuitos (piden 20) y 3
 * premium (piden 40); cada uno hace 3 descargas de 50 a 120 ms. Mientras un premium
 * espere, los gratuitos no empiezan. Indica las descargas completadas.
 *
 * CLAVES: cantidades + prioridad en un mismo monitor.
 */
public class Ej43_ServidorDeDescargas {

    /** MONITOR: el ancho de banda. */
    static class Servidor {
        private int libre = 100;
        private int premiumEsperando = 0;
        int descargas = 0;

        /** Reserva ancho de banda. */
        synchronized void reservar(int mb, boolean premium) throws InterruptedException {
            if (premium) {
                premiumEsperando++;
            }
            while (libre < mb || (!premium && premiumEsperando > 0)) {
                wait();
            }
            if (premium) {
                premiumEsperando--;
                notifyAll();
            }
            libre -= mb;
        }

        /** Devuelve el ancho de banda. */
        synchronized void liberar(int mb) {
            libre += mb;
            descargas++;
            notifyAll();
        }
    }

    /** HILO: un usuario. */
    static class Usuario implements Runnable {
        private final Servidor s;
        private final boolean premium;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Usuario(Servidor s, boolean premium) {
            this.s = s;
            this.premium = premium;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                int mb = premium ? 40 : 20;
                for (int i = 0; i < 3; i++) {
                    dormir(10, 60);
                    s.reservar(mb, premium);
                    dormir(50, 120);
                    s.liberar(mb);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza los usuarios. */
    public static void main(String[] args) throws InterruptedException {
        Servidor s = new Servidor();
        List<Runnable> tareas = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            tareas.add(new Usuario(s, i < 3));
        }
        ejecutar(tareas);
        System.out.println("Descargas: " + s.descargas + " (esperado 27)");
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
