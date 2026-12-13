package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Papá Noel duerme hasta que han vuelto sus 9 renos (salen a repartir) o hasta que 3 elfos
 * necesitan ayuda. Los renos tienen prioridad. Los renos hacen 3 viajes y cada uno de los
 * 6 elfos pide ayuda 3 veces. Si quedan menos de 3 elfos activos, basta con los que
 * queden.
 *
 * CLAVES: monitor con grupos, prioridad y un hilo que atiende dos tipos de suceso.
 */
public class Ej30_PapaNoel {

    /** MONITOR: el taller. */
    static class Taller {
        private int renos = 0;
        private int elfos = 0;
        private int renosActivos = 9;
        private int elfosActivos = 6;
        int repartos = 0;
        int ayudas = 0;

        /** Un reno llega y espera a que salga el reparto. */
        synchronized void llegaReno() throws InterruptedException {
            renos++;
            int mio = repartos + 1;
            notifyAll();
            while (repartos < mio) {
                wait();
            }
        }

        /** Un elfo pide ayuda y espera a recibirla. */
        synchronized void pideElfo() throws InterruptedException {
            while (elfos == 3) {
                wait(); // ya hay un grupo completo: al siguiente
            }
            elfos++;
            int mia = ayudas + 1;
            notifyAll();
            while (ayudas < mia) {
                wait();
            }
        }

        /** Papá Noel duerme. Devuelve "RENOS", "ELFOS" o null al terminar. */
        synchronized String despertar() throws InterruptedException {
            while (renosActivos > 0 || elfosActivos > 0) {
                if (renosActivos > 0 && renos == 9) {
                    return "RENOS";
                }
                if (elfosActivos > 0 && elfos == Math.min(3, elfosActivos)) {
                    return "ELFOS";
                }
                wait();
            }
            return null;
        }

        /** Termina la tarea y libera al grupo. */
        synchronized void terminar(String tarea) {
            if (tarea.equals("RENOS")) {
                repartos++;
                renos = 0;
            } else {
                ayudas++;
                elfos = 0;
            }
            notifyAll();
        }

        /** Un reno o un elfo se retira. */
        synchronized void retirarse(boolean reno) {
            if (reno) {
                renosActivos--;
            } else {
                elfosActivos--;
            }
            notifyAll();
        }
    }

    /** HILO: reno o elfo. */
    static class Ayudante implements Runnable {
        private final Taller taller;
        private final boolean reno;

        /** Recibe el taller y si es reno. */
        Ayudante(Taller taller, boolean reno) {
            this.taller = taller;
            this.reno = reno;
        }

        /** Hace sus 3 ciclos. */
        @Override
        public void run() {
            try {
                for (int i = 0; i < 3; i++) {
                    dormir(20, 100);
                    if (reno) {
                        taller.llegaReno();
                    } else {
                        taller.pideElfo();
                    }
                }
                taller.retirarse(reno);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: Papá Noel. */
    static class PapaNoel implements Runnable {
        private final Taller taller;

        /** Recibe el taller. */
        PapaNoel(Taller taller) {
            this.taller = taller;
        }

        /** Atiende hasta que todos se retiran. */
        @Override
        public void run() {
            try {
                String tarea;
                while ((tarea = taller.despertar()) != null) {
                    System.out.println("Papá Noel atiende a los " + tarea);
                    Thread.sleep(50);
                    taller.terminar(tarea);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza el taller. */
    public static void main(String[] args) throws InterruptedException {
        Taller t = new Taller();
        List<Runnable> tareas = new ArrayList<>(List.of(new PapaNoel(t)));
        for (int i = 0; i < 15; i++) {
            tareas.add(new Ayudante(t, i < 9));
        }
        ejecutar(tareas);
        System.out.println("Repartos: " + t.repartos + ", ayudas a elfos: " + t.ayudas);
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
