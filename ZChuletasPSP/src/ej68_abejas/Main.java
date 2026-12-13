package ej68_abejas;

import java.util.ArrayList;
import java.util.List;

/**
 * EL OSO Y LAS ABEJAS
 *
 *  - 8 abejas hacen 10 viajes cada una y dejan 1 porción de miel en el panal.
 *  - El panal admite 20 porciones. Cuando se llena, la abeja que puso la última
 *    despierta al oso, que se lo come entero (100 ms).
 *  - Mientras el panal está lleno las abejas esperan.
 *  - Queremos las veces que come el oso.
 */
public class Main {
    /** Lanza el oso como demonio y las abejas. */
    public static void main(String[] args) throws InterruptedException {
        Panal panal = new Panal(20);
        Oso oso = new Oso(panal);
        oso.setDaemon(true); // no impide que el programa termine
        oso.start();
        List<Thread> abejas = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            Thread t = new Thread(new Abeja(panal));
            abejas.add(t);
            t.start();
        }
        for (Thread t : abejas) {
            t.join();
        }
        panal.esperarOso();
        System.out.println("El oso ha comido " + panal.getFestines() + " veces (esperado 4)");
    }
}
