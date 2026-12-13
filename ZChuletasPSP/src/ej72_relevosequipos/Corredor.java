package ej72_relevosequipos;

import java.util.List;
import java.util.concurrent.Semaphore;

/** Hilo de un relevista. */
public class Corredor extends Thread {
    private final String equipo;
    private final int posicion;
    private final Semaphore[] testigo;
    private final Semaphore salida;
    private final List<String> podio;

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
            if (posicion == 0) {
                salida.acquire();
            } else {
                testigo[posicion].acquire();
            }
            sleep(50 + (int) (Math.random() * 50));
            if (posicion < 3) {
                testigo[posicion + 1].release();
            } else {
                synchronized (podio) {
                    podio.add(equipo);
                }
            }
        } catch (InterruptedException e) {
            interrupt();
        }
    }
}
