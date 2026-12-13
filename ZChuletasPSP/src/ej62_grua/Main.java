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
 *
 * IDEA CLAVE: un semáforo de 1 permiso es un "pestillo": solo un hilo a la vez.
 */
public class Main {
    /** Lanza las cuadrillas. */
    public static void main(String[] args) throws InterruptedException {
        // Se crea UNA sola grúa; las tres cuadrillas recibirán la misma.
        Grua grua = new Grua();
        List<Cuadrilla> lista = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            lista.add(new Cuadrilla(i, grua)); // aún no están en marcha, solo creadas
        }
        // Ahora sí: cada start() pone en marcha el run() en un hilo aparte.
        lista.forEach(Thread::start);
        // Esperamos a las tres; sin esto imprimiríamos el total antes de tiempo.
        for (Cuadrilla c : lista) {
            c.join();
        }
        // 3 cuadrillas x 5 plantas x 2 usos = 30
        System.out.println("Usos de la grúa: " + grua.getUsos() + " (esperado 30)");
    }
}
