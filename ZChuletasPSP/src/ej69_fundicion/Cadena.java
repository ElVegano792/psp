package ej69_fundicion;

/** Monitor con turno rotatorio. */
public class Cadena {
    private int pasos = 0;

    /** Espera a que el paso actual sea el de este puesto. */
    public synchronized void esperar(int puesto) throws InterruptedException {
        while (pasos % 3 != puesto) {
            wait();
        }
    }

    /** Da paso al siguiente puesto. */
    public synchronized void avanzar() {
        pasos++;
        notifyAll();
    }

    /** Pasos completados. */
    public synchronized int getPasos() {
        return pasos;
    }
}
