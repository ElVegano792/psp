package ej56_itv;

import java.util.ArrayList;
import java.util.List;

/**
 * LA ITV DE VALLECAS
 *
 * La estación quiere saber si con su personal actual da abasto.
 *  - Llegan 15 coches. Hay una sola cola y 2 líneas de inspección.
 *  - Revisar un coche lleva de 40 a 90 ms; el dueño espera hasta tener el resultado.
 *  - Aproximadamente 1 de cada 4 coches suspende.
 *  - Los inspectores terminan cuando no quedan coches.
 *  - Queremos saber cuántos revisa cada línea y cuántos aprueban.
 */
public class Main {
    /** Lanza inspectores y coches y muestra el resumen. */
    public static void main(String[] args) throws InterruptedException {
        Estacion estacion = new Estacion();
        Inspector a = new Inspector(estacion);
        Inspector b = new Inspector(estacion);
        a.start();
        b.start();
        List<Coche> coches = new ArrayList<>();
        for (int i = 1; i <= 15; i++) {
            Coche c = new Coche(i, estacion);
            coches.add(c);
            c.start();
        }
        for (Coche c : coches) {
            c.join();
        }
        estacion.cerrar();
        a.join();
        b.join();
        System.out.println("Línea 1: " + a.getRevisados() + ", línea 2: " + b.getRevisados());
        System.out.println("Aprobados: " + coches.stream().filter(Coche::aprobo).count() + " de 15");
    }
}
