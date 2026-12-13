package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Un aparcamiento tiene 6 plazas. Un coche ocupa 1 plaza y un camión ocupa 2. Hay 10
 * coches y 4 camiones y cada vehículo aparca 3 veces (aparcado de 30 a 80 ms). Para que
 * los camiones no sufran inanición, mientras haya un camión esperando no entran más
 * coches. Muestra el máximo de plazas ocupadas a la vez y los aparcamientos realizados.
 *
 * CLAVES: monitor donde cada hilo pide una CANTIDAD distinta de recurso; evitar inanición.
 */
public class Ej03_ParkingCochesCamiones {

    /** MONITOR: las plazas. */
    static class Parking {
        private static final int PLAZAS = 6;
        private int libres = PLAZAS;
        private int camionesEsperando = 0;
        int maximoOcupado = 0;
        int aparcamientos = 0;

        /** Espera hasta que haya sitio y ocupa las plazas (1 coche, 2 camión). */
        synchronized void entrar(int tam) throws InterruptedException {
            boolean camion = tam == 2;
            if (camion) {
                camionesEsperando++;
            }
            while (libres < tam || (!camion && camionesEsperando > 0)) {
                wait();
            }
            if (camion) {
                camionesEsperando--;
                notifyAll();
            }
            libres -= tam;
            maximoOcupado = Math.max(maximoOcupado, PLAZAS - libres);
            aparcamientos++;
        }

        /** Libera las plazas. */
        synchronized void salir(int tam) {
            libres += tam;
            notifyAll();
        }
    }

    /** HILO: un vehículo. */
    static class Vehiculo implements Runnable {
        private final Parking parking;
        private final int tam;

        /** Recibe el parking y las plazas que necesita. */
        Vehiculo(Parking parking, int tam) {
            this.parking = parking;
            this.tam = tam;
        }

        /** Aparca 3 veces. */
        @Override
        public void run() {
            try {
                for (int i = 0; i < 3; i++) {
                    dormir(20, 60);
                    parking.entrar(tam);
                    dormir(30, 80);
                    parking.salir(tam);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza coches y camiones y muestra el resumen. */
    public static void main(String[] args) throws InterruptedException {
        Parking p = new Parking();
        List<Runnable> tareas = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            tareas.add(new Vehiculo(p, 1));
        }
        for (int i = 0; i < 4; i++) {
            tareas.add(new Vehiculo(p, 2));
        }
        ejecutar(tareas);
        System.out.println("Máximo ocupado: " + p.maximoOcupado + " de 6");
        System.out.println("Aparcamientos: " + p.aparcamientos + " (esperado 42)");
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
