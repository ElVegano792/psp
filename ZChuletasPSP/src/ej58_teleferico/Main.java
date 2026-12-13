package ej58_teleferico;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * TELEFÉRICO DE CASA DE CAMPO
 *
 *  - La cabina admite 4 personas y 300 kilos.
 *  - Esperan 14 pasajeros que pesan de 50 a 110 kilos.
 *  - La cabina sale cuando hay 4, cuando alguien no puede subir por peso
 *    o cuando ya no queda nadie abajo. El viaje (ida y vuelta) dura 80 ms.
 *  - Queremos saber en cada viaje cuántos van y cuánto pesan.
 */
public class Main {
    /** Lanza la cabina y los pasajeros. */
    public static void main(String[] args) throws InterruptedException {
        Cabina cabina = new Cabina(14);
        ExecutorService pool = Executors.newCachedThreadPool();
        pool.execute(new Operario(cabina));
        for (int i = 0; i < 14; i++) {
            pool.execute(new Pasajero(cabina, 50 + (int) (Math.random() * 61)));
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        System.out.println("Todos arriba");
    }
}
