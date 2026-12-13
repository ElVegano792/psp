package ej57_pizzeria;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * PIZZERÍA LA NONNA
 *
 *  - 2 pizzeros preparan 10 pizzas cada uno (20 a 50 ms).
 *  - En el horno caben 4 pizzas; si está lleno, el pizzero espera.
 *  - 1 hornero tarda 30 ms en sacar y cortar cada pizza.
 *  - El hornero se va cuando ha sacado las 20.
 * Hazlo con semáforos.
 *
 * CÓMO PENSARLO
 *  ¿Quién actúa?        2 pizzeros (productores) y 1 hornero (consumidor).
 *  ¿Qué comparten?      El horno.
 *  ¿Cuándo esperan?     El pizzero si no hay sitio; el hornero si no hay pizzas.
 *  ¿Cuándo termina?     Cada pizzero tras 10 pizzas y el hornero tras 20.
 *  ¿Semáforo o monitor? Solo hay que CONTAR sitios y pizzas: semáforos.
 */
public class Main {
    /** Prepara el horno y los trabajadores. */
    public static void main(String[] args) throws InterruptedException {
        // UN solo horno, que se pasa a todos: así lo comparten.
        Horno horno = new Horno(4);
        // El hornero necesita saber el total (2 x 10 = 20) para saber cuándo irse.
        Hornero hornero = new Hornero(horno, 20);
        // Pool de 3 hilos: exactamente uno por trabajador (2 pizzeros + 1 hornero).
        // Con menos hilos, los pizzeros podrían llenar el horno sin que el hornero llegara a arrancar.
        ExecutorService pool = Executors.newFixedThreadPool(3);
        pool.execute(new Pizzero(horno, 10)); // execute() pone en marcha el run() en un hilo del pool
        pool.execute(new Pizzero(horno, 10));
        pool.execute(hornero);
        pool.shutdown();                            // no habrá más tareas
        pool.awaitTermination(1, TimeUnit.MINUTES); // el main espera a que terminen las tres
        System.out.println("Pizzas sacadas: " + hornero.getSacadas() + " (esperado 20)");
    }
}
