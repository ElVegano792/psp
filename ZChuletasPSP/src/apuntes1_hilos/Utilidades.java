package apuntes1_hilos;

/** Funciones generales que puedes copiar a cualquier ejercicio. */
public class Utilidades {
    /** Duerme un tiempo al azar entre min y max milisegundos (ambos incluidos). */
    public static void dormir(int min, int max) throws InterruptedException {
        // sleep() duerme el hilo, pero NO suelta los cerrojos que tenga cogidos.
        Thread.sleep(min + (int) (Math.random() * (max - min + 1)));
    }
}
