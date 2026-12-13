package ej75_transferencias;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * BANCO SIN BLOQUEOS
 *
 *  - Hay 4 cuentas con 1000 euros cada una.
 *  - 6 cajeros hacen 50 transferencias cada uno entre dos cuentas al azar (1 a 100 euros).
 *  - No se puede dejar una cuenta en negativo (si no hay saldo, no se hace).
 *  - Evita el interbloqueo. Al final debe haber 4000 euros en total.
 */
public class Main {
    /** Lanza los cajeros y comprueba el dinero. */
    public static void main(String[] args) throws InterruptedException {
        Cuenta[] cuentas = new Cuenta[4];
        for (int i = 0; i < 4; i++) {
            cuentas[i] = new Cuenta(i, 1000);
        }
        ExecutorService pool = Executors.newFixedThreadPool(6);
        for (int i = 0; i < 6; i++) {
            pool.execute(new Cajero(cuentas));
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        int total = 0;
        for (Cuenta c : cuentas) {
            total += c.saldo;
        }
        System.out.println("Total: " + total + " (esperado 4000)");
    }
}
