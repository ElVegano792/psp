package ej78_lonja;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * LA LONJA DE PESCADO
 *
 *  - 3 barcos descargan 6 cajas cada uno (30 a 60 ms) en un muelle donde caben 5.
 *  - Cada caja es de merluza (30 euros) o de sardina (10 euros).
 *  - 2 compradores: uno solo compra merluza y otro solo sardina.
 *  - Queremos cuántas cajas compra cada uno y lo que gasta.
 */
public class Main {
    /** Lanza barcos y compradores. */
    public static void main(String[] args) throws InterruptedException {
        Muelle muelle = new Muelle(3);
        Comprador merluza = new Comprador(muelle, "merluza", 30);
        Comprador sardina = new Comprador(muelle, "sardina", 10);
        ExecutorService pool = Executors.newFixedThreadPool(5);
        pool.execute(merluza);
        pool.execute(sardina);
        for (int i = 0; i < 3; i++) {
            pool.execute(new Barco(muelle));
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        System.out.println("Merluza: " + merluza.getCajas() + " cajas, " + merluza.getGasto() + " euros");
        System.out.println("Sardina: " + sardina.getCajas() + " cajas, " + sardina.getGasto() + " euros");
        System.out.println("Total cajas: " + (merluza.getCajas() + sardina.getCajas()) + " (18)");
    }
}
