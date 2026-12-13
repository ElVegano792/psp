package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Es el reparto de comida de la práctica IV-B resuelto SOLO con semáforos. 2 cocineros
 * (uno hace 15 hamburguesas, 0 a 300 ms; otro 15 pizzas, 0 a 200 ms) dejan la comida en un
 * armario de 5 huecos; no cocinan hasta tener hueco. 4 repartidores reparten (300 a 600
 * ms), primero hamburguesas. Cuando no quede comida ni cocineros, terminan. Indica lo
 * repartido por cada uno.
 *
 * CLAVES: semáforos huecos + comidas + mutex. Compáralo con la versión monitor. APRENDE
 * ESTE PRIMERO.
 */
public class Ej13_RestauranteConSemaforos {

    /** Recurso compartido protegido solo con semáforos. */
    static class Armario {
        private final Semaphore huecos = new Semaphore(5);  // sitios libres
        private final Semaphore comidas = new Semaphore(0); // platos para recoger
        private final Semaphore mutex = new Semaphore(1);   // protege los contadores
        private int hamburguesas = 0;
        private int pizzas = 0;
        private int cocineros = 2;

        /** El cocinero aparta un hueco antes de cocinar. */
        void reservarHueco() throws InterruptedException {
            huecos.acquire();
        }

        /** Deja el plato y avisa a un repartidor. */
        void depositar(boolean hamburguesa) throws InterruptedException {
            mutex.acquire();
            if (hamburguesa) {
                hamburguesas++;
            } else {
                pizzas++;
            }
            mutex.release();
            comidas.release();
        }

        /** El último cocinero da 4 permisos extra para despertar a los 4 repartidores. */
        void cocineroTermina() throws InterruptedException {
            mutex.acquire();
            boolean ultimo = --cocineros == 0;
            mutex.release();
            if (ultimo) {
                comidas.release(4);
            }
        }

        /** Devuelve "H", "P" o null si ya no queda nada. */
        String recoger() throws InterruptedException {
            comidas.acquire();
            mutex.acquire();
            String plato = null;
            if (hamburguesas > 0) {
                hamburguesas--;
                plato = "H";
            } else if (pizzas > 0) {
                pizzas--;
                plato = "P";
            }
            mutex.release();
            if (plato != null) {
                huecos.release();
            }
            return plato;
        }
    }

    /** HILO productor. */
    static class Cocinero implements Runnable {
        private final Armario armario;
        private final boolean hamburguesa;

        /** Recibe el armario y su especialidad. */
        Cocinero(Armario armario, boolean hamburguesa) {
            this.armario = armario;
            this.hamburguesa = hamburguesa;
        }

        /** Cocina 15 platos y avisa al terminar. */
        @Override
        public void run() {
            try {
                for (int i = 0; i < 15; i++) {
                    armario.reservarHueco();
                    dormir(0, hamburguesa ? 300 : 200);
                    armario.depositar(hamburguesa);
                }
                armario.cocineroTermina();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** HILO consumidor. */
    static class Repartidor implements Runnable {
        private final Armario armario;
        int hamburguesas = 0;
        int pizzas = 0;

        /** Recibe el armario. */
        Repartidor(Armario armario) {
            this.armario = armario;
        }

        /** Reparte hasta recibir null. */
        @Override
        public void run() {
            try {
                String plato;
                while ((plato = armario.recoger()) != null) {
                    dormir(300, 600);
                    if (plato.equals("H")) {
                        hamburguesas++;
                    } else {
                        pizzas++;
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Lanza el restaurante y muestra el resumen. */
    public static void main(String[] args) throws InterruptedException {
        Armario a = new Armario();
        List<Repartidor> reps = new ArrayList<>();
        List<Runnable> tareas = new ArrayList<>(List.of(new Cocinero(a, true), new Cocinero(a, false)));
        for (int i = 0; i < 4; i++) {
            reps.add(new Repartidor(a));
        }
        tareas.addAll(reps);
        ejecutar(tareas);
        reps.forEach(r -> System.out.println(r.hamburguesas + " hamburguesas, " + r.pizzas + " pizzas"));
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
