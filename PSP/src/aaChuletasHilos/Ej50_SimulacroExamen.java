package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * SIMULACRO. Un aeropuerto de carga tiene 2 muelles. Llegan aviones continuamente (uno
 * cada 40 a 90 ms) con 1 a 3 palés; los aviones urgentes (1 de cada 4) tienen prioridad
 * para ocupar muelle. Cada palé tarda 30 ms en descargarse a un almacén donde caben 6. 3
 * camiones se llevan los palés de uno en uno (80 a 140 ms). Tras 2 segundos dejan de
 * llegar aviones; los que ya han llegado descargan y los camiones vacían el almacén antes
 * de irse. Indica aviones, palés descargados y palés por camión.
 *
 * CLAVES: junta prioridad, productor-consumidor, fin por tiempo e informe.
 */
public class Ej50_SimulacroExamen {

    /** MONITOR: muelles y almacén. */
    static class Aeropuerto {
        private int muelles = 2;
        private int urgentesEsperando = 0;
        private int palesAlmacen = 0;
        private int avionesActivos = 0;
        private boolean abierto = true;
        int aviones = 0;
        int descargados = 0;

        /** Registra la llegada de un avión. */
        synchronized void llega() {
            aviones++;
            avionesActivos++;
        }

        /** Espera muelle respetando la prioridad. */
        synchronized void atracar(boolean urgente) throws InterruptedException {
            if (urgente) {
                urgentesEsperando++;
            }
            while (muelles == 0 || (!urgente && urgentesEsperando > 0)) {
                wait();
            }
            if (urgente) {
                urgentesEsperando--;
                notifyAll();
            }
            muelles--;
        }

        /** Guarda un palé cuando haya sitio. */
        synchronized void descargar() throws InterruptedException {
            while (palesAlmacen == 6) {
                wait();
            }
            palesAlmacen++;
            descargados++;
            notifyAll();
        }

        /** El avión deja el muelle y se va. */
        synchronized void despegar() {
            muelles++;
            avionesActivos--;
            notifyAll();
        }

        /** Coge un palé; false cuando ya no habrá más. */
        synchronized boolean cargarCamion() throws InterruptedException {
            while (palesAlmacen == 0 && (abierto || avionesActivos > 0)) {
                wait();
            }
            if (palesAlmacen == 0) {
                return false;
            }
            palesAlmacen--;
            notifyAll();
            return true;
        }

        /** Dejan de llegar aviones. */
        synchronized void cerrar() {
            abierto = false;
            notifyAll();
        }
    }

    /** HILO: un avión. */
    static class Avion implements Runnable {
        private final Aeropuerto a;
        private final boolean urgente;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Avion(Aeropuerto a, boolean urgente) {
            this.a = a;
            this.urgente = urgente;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                int pales = ThreadLocalRandom.current().nextInt(1, 4);
                a.atracar(urgente);
                for (int i = 0; i < pales; i++) {
                    Thread.sleep(30);
                    a.descargar();
                }
                a.despegar();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: un camión. */
    static class Camion implements Runnable {
        private final Aeropuerto a;
        int pales = 0;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Camion(Aeropuerto a) {
            this.a = a;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                while (a.cargarCamion()) {
                    dormir(80, 140);
                    pales++;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: la torre de control. */
    static class Torre implements Runnable {
        private final Aeropuerto a;

        /** Constructor: recibe sus datos y el recurso compartido. */
        Torre(Aeropuerto a) {
            this.a = a;
        }

        /** Comportamiento del hilo. */
        @Override
        public void run() {
            try {
                ExecutorService pista = Executors.newCachedThreadPool();
                long fin = System.currentTimeMillis() + 2000;
                for (int n = 1; System.currentTimeMillis() < fin; n++) {
                    dormir(40, 90);
                    a.llega(); // se cuenta ANTES de lanzar el hilo
                    pista.execute(new Avion(a, n % 4 == 0));
                }
                a.cerrar();
                pista.shutdown();
                pista.awaitTermination(1, TimeUnit.MINUTES);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza el aeropuerto. */
    public static void main(String[] args) throws InterruptedException {
        Aeropuerto a = new Aeropuerto();
        List<Camion> camiones = List.of(new Camion(a), new Camion(a), new Camion(a));
        List<Runnable> tareas = new ArrayList<>(camiones);
        tareas.add(new Torre(a));
        ejecutar(tareas);
        System.out.println("Aviones: " + a.aviones + ", palés: " + a.descargados);
        int total = 0;
        for (Camion c : camiones) {
            System.out.println("Camión: " + c.pales);
            total += c.pales;
        }
        System.out.println("Cuadra: " + (total == a.descargados));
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
