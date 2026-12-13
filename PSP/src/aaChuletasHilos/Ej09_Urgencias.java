package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * En urgencias hay 3 médicos. Una recepción registra 20 pacientes (uno cada 5 a 30 ms) con
 * gravedad ROJA, AMARILLA o VERDE. Cada médico atiende siempre al paciente más grave que
 * esté esperando y, a igual gravedad, al que llegó antes (50 a 120 ms). Cuando la
 * recepción cierra y no quedan pacientes, los médicos terminan. Indica cuántos pacientes
 * de cada color atiende cada médico.
 *
 * CLAVES: monitor con prioridad de 3 niveles: una cola por nivel.
 */
public class Ej09_Urgencias {

    enum Gravedad { ROJA, AMARILLA, VERDE } // de más a menos urgente

    /** MONITOR: la sala de espera. */
    static class Sala {
        private final Map<Gravedad, Queue<Integer>> colas = new EnumMap<>(Gravedad.class);
        private boolean cerrada = false;

        /** Crea una cola por gravedad. */
        Sala() {
            for (Gravedad g : Gravedad.values()) {
                colas.put(g, new ArrayDeque<>());
            }
        }

        /** La recepción registra un paciente. */
        synchronized void llegar(int id, Gravedad g) {
            colas.get(g).add(id);
            notifyAll();
        }

        /** Devuelve la gravedad del siguiente paciente, o null si hay que terminar. */
        synchronized Gravedad atender() throws InterruptedException {
            while (vacia() && !cerrada) {
                wait();
            }
            for (Gravedad g : Gravedad.values()) { // recorre en orden de urgencia
                Integer id = colas.get(g).poll();
                if (id != null) {
                    System.out.println("Atendiendo paciente " + id + " " + g);
                    return g;
                }
            }
            return null;
        }

        /** Indica si no hay nadie esperando. */
        private boolean vacia() {
            return colas.values().stream().allMatch(Queue::isEmpty);
        }

        /** La recepción cierra. */
        synchronized void cerrar() {
            cerrada = true;
            notifyAll();
        }
    }

    /** HILO productor: la recepción. */
    static class Recepcion implements Runnable {
        private final Sala sala;

        /** Recibe la sala. */
        Recepcion(Sala sala) {
            this.sala = sala;
        }

        /** Registra 20 pacientes y cierra. */
        @Override
        public void run() {
            try {
                for (int i = 1; i <= 20; i++) {
                    dormir(5, 30);
                    int azar = ThreadLocalRandom.current().nextInt(3);
                    sala.llegar(i, Gravedad.values()[azar]);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                sala.cerrar();
            }
        }
    }

    /** HILO consumidor: un médico. */
    static class Medico implements Runnable {
        private final Sala sala;
        final int[] porColor = new int[3];

        /** Recibe la sala. */
        Medico(Sala sala) {
            this.sala = sala;
        }

        /** Atiende hasta que no queden pacientes. */
        @Override
        public void run() {
            try {
                Gravedad g;
                while ((g = sala.atender()) != null) {
                    dormir(50, 120);
                    porColor[g.ordinal()]++;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza recepción y médicos. */
    public static void main(String[] args) throws InterruptedException {
        Sala sala = new Sala();
        List<Medico> medicos = List.of(new Medico(sala), new Medico(sala), new Medico(sala));
        List<Runnable> tareas = new ArrayList<>(medicos);
        tareas.add(new Recepcion(sala));
        ejecutar(tareas);
        for (int i = 0; i < 3; i++) {
            System.out.println("Médico " + (i + 1) + " [rojos, amarillos, verdes]: "
                    + Arrays.toString(medicos.get(i).porColor));
        }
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
