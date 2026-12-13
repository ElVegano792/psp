package ej62_grua;

import java.util.concurrent.Semaphore;

/** La grúa: el recurso que se disputan las cuadrillas. */
public class Grua {
    // 1 permiso = la grúa está libre. El 'true' lo hace justo: pasan en orden de llegada.
    private final Semaphore libre = new Semaphore(1, true);
    private int usos = 0; // solo se toca teniendo el permiso, así que está protegido

    /** Usa la grúa durante 30 ms. */
    public void usar(String tarea) throws InterruptedException {
        libre.acquire(); // cojo el permiso; si otra cuadrilla la tiene, espero aquí
        try {
            usos++;                    // nadie más puede estar en esta línea a la vez
            System.out.println(tarea);
            Thread.sleep(30);          // tengo la grúa ocupada 30 ms
        } finally {
            libre.release();           // finally: la suelto SIEMPRE, aunque algo falle
        }
    }

    /** Usos totales (se lee cuando ya han terminado todos). */
    public int getUsos() {
        return usos;
    }
}
