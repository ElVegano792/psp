package ej72_relevosequipos;

import java.util.List;
import java.util.concurrent.Semaphore;

/** Hilo de un relevista. */
public class Corredor extends Thread {
    private final String equipo;        // "Rojo", "Azul" o "Verde"
    private final int posicion;         // 0 es el primero del relevo y 3 el último
    private final Semaphore[] testigo;  // los 4 semáforos de MI equipo
    private final Semaphore salida;     // señal de salida, común a los tres equipos
    private final List<String> podio;   // lista común de llegada

    /** Recibe equipo, posición, testigos, señal de salida y podio. */
    public Corredor(String equipo, int posicion, Semaphore[] testigo, Semaphore salida, List<String> podio) {
        this.equipo = equipo;
        this.posicion = posicion;
        this.testigo = testigo;
        this.salida = salida;
        this.podio = podio;
    }

    /** Espera, corre y entrega el testigo. */
    @Override
    public void run() {
        try {
            // PASO 1: esperar mi turno.
            if (posicion == 0) {
                // Soy el primero: espero el pistoletazo del main (salida.release(3)).
                salida.acquire();
            } else {
                // No soy el primero: me duermo en MI semáforo hasta que el anterior me lo libere.
                testigo[posicion].acquire();
            }

            // PASO 2: corro mi tramo (entre 50 y 100 ms).
            sleep(50 + (int) (Math.random() * 50));

            // PASO 3: ya he llegado. ¿Queda alguien detrás de mí?
            if (posicion < 3) {
                // Sí (soy el 0, 1 o 2): doy un permiso al semáforo DEL SIGUIENTE.
                // Estaba dormido en su acquire() del PASO 1; ahora despierta y empieza a correr.
                testigo[posicion + 1].release();
            } else {
                // No (soy el 3, el último): mi equipo ha terminado y lo apunto en el podio.
                // synchronized porque los últimos de los 3 equipos comparten la lista
                // y ArrayList no aguanta que dos hilos escriban a la vez.
                synchronized (podio) {
                    podio.add(equipo);
                }
            }
        } catch (InterruptedException e) {
            // Alguien ha interrumpido el hilo mientras dormía: dejamos la marca puesta y salimos.
            interrupt();
        }
    }
}
