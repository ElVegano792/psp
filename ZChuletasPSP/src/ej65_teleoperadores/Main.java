package ej65_teleoperadores;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * ATENCIÓN AL CLIENTE
 *
 *  - Hay 2 operadores. Llaman 14 clientes.
 *  - Cada llamada dura de 80 a 150 ms.
 *  - Si un cliente lleva 200 ms esperando, cuelga.
 *  - Queremos las llamadas atendidas y las perdidas.
 * Usa wait(tiempo).
 */
public class Main {
    /** Lanza las llamadas. */
    public static void main(String[] args) throws InterruptedException {
        Centralita centralita = new Centralita(2);
        ExecutorService pool = Executors.newCachedThreadPool();
        for (int i = 1; i <= 14; i++) {
            pool.execute(new Cliente(i, centralita));
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        System.out.println("Atendidas: " + centralita.getAtendidas() + ", perdidas: " + centralita.getPerdidas());
    }
}
