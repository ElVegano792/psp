package apuntes4_productorconsumidor;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * APUNTES 4: PRODUCTOR - CONSUMIDOR (lo más preguntado)
 *
 * Unos hilos PRODUCEN cosas y las dejan en un almacén con capacidad limitada;
 * otros las CONSUMEN.
 *  - Almacén lleno  -> el productor espera.
 *  - Almacén vacío  -> el consumidor espera.
 *
 * EL PROBLEMA DEL FINAL: ¿cómo sabe el consumidor que ya no vendrá nada más?
 * Aquí: el almacén cuenta los productores que siguen activos. Cuando son 0 y no
 * queda nada, sacar() devuelve null y el consumidor termina.
 *
 * Se resuelve igual con monitor (AlmacenMonitor) o con semáforos (AlmacenSemaforos).
 */
public class Main {
    /** Prueba las dos versiones. */
    public static void main(String[] args) throws InterruptedException {
        probarMonitor();
        probarSemaforos();
    }

    /** 2 productores de 10 y 3 consumidores, con monitor. */
    static void probarMonitor() throws InterruptedException {
        AlmacenMonitor almacen = new AlmacenMonitor(5, 2);
        ExecutorService pool = Executors.newFixedThreadPool(5);
        for (int i = 0; i < 2; i++) {
            pool.execute(() -> {                      // PRODUCTOR
                try {
                    for (int n = 0; n < 10; n++) {
                        Thread.sleep(10);             // fabrica (fuera del monitor)
                        almacen.meter("pieza");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    almacen.productorTermina();       // imprescindible
                }
            });
        }
        for (int i = 0; i < 3; i++) {
            pool.execute(() -> {                      // CONSUMIDOR
                try {
                    while (almacen.sacar() != null) { // null = se acabó
                        Thread.sleep(20);             // consume (fuera del monitor)
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        System.out.println("Monitor: consumidas " + almacen.getSacadas() + " (20)");
    }

    /** Con semáforos el final se hace sabiendo cuántas hay en total. */
    static void probarSemaforos() throws InterruptedException {
        AlmacenSemaforos almacen = new AlmacenSemaforos(5);
        Thread productor = new Thread(() -> {
            try {
                for (int n = 0; n < 20; n++) {
                    almacen.meter("pieza " + n);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        Thread consumidor = new Thread(() -> {
            try {
                for (int n = 0; n < 20; n++) {      // sabe que son 20
                    almacen.sacar();
                }
                System.out.println("Semáforos: consumidas 20 (20)");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        productor.start();
        consumidor.start();
        productor.join();
        consumidor.join();
    }
}
