package ej64_lecheria;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * LA GRANJA LECHERA
 *
 *  - 4 ganaderos ordeñan 6 veces cada uno; cada vez sacan 20 litros (30 a 70 ms).
 *  - El tanque admite 200 litros.
 *  - El camión de la central solo carga cuando el tanque está LLENO (100 ms),
 *    salvo al final, que se lleva lo que quede.
 *  - Queremos los viajes del camión y los litros transportados.
 */
public class Main {
    /** Lanza la granja. */
    public static void main(String[] args) throws InterruptedException {
        Tanque tanque = new Tanque(4);
        Camion camion = new Camion(tanque);
        ExecutorService pool = Executors.newFixedThreadPool(5);
        pool.execute(camion);
        for (int i = 0; i < 4; i++) {
            pool.execute(new Ganadero(tanque));
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        System.out.println("Viajes: " + camion.getViajes() + ", litros: " + camion.getLitros() + " (480)");
    }
}
