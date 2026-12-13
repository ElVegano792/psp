package ej54_juguetes;

/** Monitor: el saco de juguetes. */
public class Saco {

    private final int capacidad;
    private int juguetes = 0;

    /** Recibe la capacidad. */
    public Saco(int capacidad) {
        this.capacidad = capacidad;
    }

    /** Mete un juguete cuando haya sitio. */
    public synchronized void meter() throws InterruptedException {
        while (juguetes == capacidad) {
            wait(); // shutdownNow() lo despierta con InterruptedException
        }
        juguetes++;
        notifyAll();
    }

    /** Saca un juguete cuando haya alguno. */
    public synchronized void sacar() throws InterruptedException {
        while (juguetes == 0) {
            wait();
        }
        juguetes--;
        notifyAll();
    }

    /** Devuelve los juguetes que hay. */
    public synchronized int cuantos() {
        return juguetes;
    }
}
