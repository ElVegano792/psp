package ej61_electrolinera;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * LA ELECTROLINERA
 *
 *  - Hay 3 cargadores.
 *  - Llegan 9 coches particulares (cargan 100 ms) y 4 taxis (cargan 60 ms).
 *  - Si hay taxis esperando, pasan antes que los particulares.
 *  - Queremos el número de cargas y la energía total (particular 40 kWh, taxi 25).
 */
public class Main {
    /** Lanza los vehículos. */
    public static void main(String[] args) throws InterruptedException {
        Cargadores cargadores = new Cargadores(3);
        ExecutorService pool = Executors.newCachedThreadPool();
        for (int i = 0; i < 13; i++) {
            pool.execute(new Vehiculo(cargadores, i < 4));
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        System.out.println("Cargas: " + cargadores.getCargas() + ", kWh: " + cargadores.getEnergia() + " (460)");
    }
}
