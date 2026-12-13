package ej66_montacargas;

import java.util.List;

/**
 * EL MONTACARGAS DEL ALMACÉN
 *
 *  - 3 mozos llevan 4 cajas cada uno al montacargas, que admite 3 cajas.
 *  - El montacargas sube cuando está lleno (o cuando ya no van a llegar más),
 *    tarda 60 ms en subir y bajar, y mientras tanto no se puede cargar.
 *  - Queremos el número de subidas.
 */
public class Main {
    /** Lanza el montacargas y los mozos. */
    public static void main(String[] args) throws InterruptedException {
        Montacargas m = new Montacargas(12);
        Ascensorista a = new Ascensorista(m);
        a.start();
        List<Mozo> mozos = List.of(new Mozo(m), new Mozo(m), new Mozo(m));
        mozos.forEach(Thread::start);
        for (Mozo mozo : mozos) {
            mozo.join();
        }
        a.join();
        System.out.println("Subidas: " + a.getSubidas() + " (esperado 4)");
    }
}
