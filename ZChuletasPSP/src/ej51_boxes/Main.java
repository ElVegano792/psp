package ej51_boxes;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;

/**
 * GRAN PREMIO DEL JARAMA
 *
 * Una escudería no da abasto en los boxes y quiere simular su carrera.
 *
 *  - Corren 6 coches y cada uno debe dar 10 vueltas (cada vuelta, de 80 a 120 ms).
 *  - Al terminar las vueltas 3 y 7 deben entrar a cambiar ruedas.
 *  - Solo hay 2 equipos de mecánicos: si están ocupados, el coche espera.
 *  - El cambio de ruedas dura entre 30 y 60 ms.
 *  - Queremos saber el orden de llegada y el tiempo que ha esperado cada coche.
 *
 * ESTILO: la clase hilo EXTIENDE Thread, el semáforo se usa desde el propio hilo
 * y el main usa start() y join() en lugar de ExecutorService.
 */
public class Main {

    /** Crea los coches, los arranca, espera a que acaben y muestra la clasificación. */
    public static void main(String[] args) throws InterruptedException {
        Semaphore boxes = new Semaphore(2, true);
        Podio podio = new Podio();
        List<Coche> coches = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            coches.add(new Coche("Coche " + i, boxes, podio));
        }
        for (Coche coche : coches) {
            coche.start();
        }
        for (Coche coche : coches) {
            coche.join();
        }
        System.out.println("Orden de llegada: " + podio.getOrden());
        for (Coche coche : coches) {
            System.out.println(coche.getName() + " esperó " + coche.getEsperado() + " ms en boxes");
        }
    }
}
