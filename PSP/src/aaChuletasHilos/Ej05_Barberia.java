package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Una barbería tiene 2 barberos y 4 sillas de espera. Llegan 25 clientes (uno cada 10 a 40
 * ms). Si no hay silla libre el cliente se marcha; si la hay, espera a que un barbero le
 * corte el pelo (50 a 120 ms) y no se va hasta que terminan. Cuando ya no vayan a llegar
 * clientes y no quede nadie, los barberos cierran. Indica clientes atendidos por barbero y
 * clientes perdidos.
 *
 * CLAVES: monitor, cola con rechazo si está llena y el cliente ESPERA a que terminen su
 * servicio.
 */
public class Ej05_Barberia {

    /** MONITOR: la barbería. */
    static class Barberia {
        private final Queue<Integer> sillas = new ArrayDeque<>();
        private final Set<Integer> terminados = new HashSet<>();
        private boolean cerrada = false;
        int perdidos = 0;

        /** El cliente se sienta. Devuelve false si no hay sitio. */
        synchronized boolean sentarse(int cliente) {
            if (sillas.size() == 4) {
                perdidos++;
                return false;
            }
            sillas.add(cliente);
            notifyAll();
            return true;
        }

        /** El barbero llama al siguiente. Devuelve null si hay que cerrar. */
        synchronized Integer siguiente() throws InterruptedException {
            while (sillas.isEmpty() && !cerrada) {
                wait();
            }
            return sillas.poll(); // poll devuelve null si está vacía
        }

        /** El barbero avisa de que ha acabado con un cliente. */
        synchronized void terminar(int cliente) {
            terminados.add(cliente);
            notifyAll();
        }

        /** El cliente espera hasta que su corte esté hecho. */
        synchronized void esperarCorte(int cliente) throws InterruptedException {
            while (!terminados.contains(cliente)) {
                wait();
            }
        }

        /** Ya no llegarán más clientes. */
        synchronized void cerrar() {
            cerrada = true;
            notifyAll();
        }
    }

    /** HILO: un barbero. */
    static class Barbero implements Runnable {
        private final Barberia barberia;
        int atendidos = 0;

        /** Recibe la barbería. */
        Barbero(Barberia barberia) {
            this.barberia = barberia;
        }

        /** Atiende clientes hasta el cierre. */
        @Override
        public void run() {
            try {
                Integer cliente;
                while ((cliente = barberia.siguiente()) != null) {
                    dormir(50, 120);
                    atendidos++;
                    barberia.terminar(cliente);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO: genera los clientes, espera a que se vayan y cierra. */
    static class Puerta implements Runnable {
        private final Barberia barberia;

        /** Recibe la barbería. */
        Puerta(Barberia barberia) {
            this.barberia = barberia;
        }

        /** Crea un hilo por cliente y al final cierra la barbería. */
        @Override
        public void run() {
            ExecutorService clientes = Executors.newCachedThreadPool();
            try {
                for (int i = 1; i <= 25; i++) {
                    dormir(10, 40);
                    int id = i;
                    clientes.execute(() -> visitar(id));
                }
                clientes.shutdown();
                clientes.awaitTermination(1, TimeUnit.MINUTES);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                barberia.cerrar();
            }
        }

        /** Lo que hace cada cliente. */
        private void visitar(int id) {
            try {
                if (barberia.sentarse(id)) {
                    barberia.esperarCorte(id);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Ejecuta la barbería y muestra el resumen. */
    public static void main(String[] args) throws InterruptedException {
        Barberia b = new Barberia();
        Barbero b1 = new Barbero(b);
        Barbero b2 = new Barbero(b);
        ejecutar(List.of(b1, b2, new Puerta(b)));
        System.out.println("Barbero 1: " + b1.atendidos + ", barbero 2: " + b2.atendidos);
        System.out.println("Perdidos: " + b.perdidos + ". Suma: " + (b1.atendidos + b2.atendidos + b.perdidos));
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
