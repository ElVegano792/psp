package ej69_fundicion;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * LA FUNDICIÓN
 *
 *  - Tres operarios trabajan en cadena sobre la misma pieza, siempre en orden:
 *    funde, moldea, pule. Luego vuelve a fundirse la siguiente.
 *  - Se fabrican 6 piezas. Cada paso dura 20 ms.
 */
public class Main {
    /** Lanza los tres operarios. */
    public static void main(String[] args) throws InterruptedException {
        Cadena cadena = new Cadena();
        String[] pasos = {"funde", "moldea", "pule"};
        ExecutorService pool = Executors.newFixedThreadPool(3);
        for (int i = 0; i < 3; i++) {
            pool.execute(new Operario(cadena, i, pasos[i]));
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        System.out.println("Pasos hechos: " + cadena.getPasos() + " (esperado 18)");
    }
}
