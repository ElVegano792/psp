package ej62_grua;

import java.util.ArrayList;
import java.util.List;

/**
 * LA OBRA DEL NUEVO BARRIO
 *
 *  - Hay 1 sola grúa y 3 cuadrillas.
 *  - Cada cuadrilla levanta 5 plantas. Para cada planta necesita la grúa 2 veces
 *    (subir material y colocar vigas), 30 ms cada una, y entre medias fragua 50 ms.
 *  - La grúa se concede por orden de petición.
 *  - Queremos cuántas veces se usa la grúa.
 */
public class Main {
    /** Lanza las cuadrillas. */
    public static void main(String[] args) throws InterruptedException {
        Grua grua = new Grua();
        List<Cuadrilla> lista = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            lista.add(new Cuadrilla(i, grua));
        }
        lista.forEach(Thread::start);
        for (Cuadrilla c : lista) {
            c.join();
        }
        System.out.println("Usos de la grúa: " + grua.getUsos() + " (esperado 30)");
    }
}
