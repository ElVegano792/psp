package ej68_abejas;

/** Monitor del panal. */
public class Panal {
    private final int capacidad;
    private int miel = 0;
    private int festines = 0;

    /** Recibe la capacidad. */
    public Panal(int capacidad) {
        this.capacidad = capacidad;
    }

    /** Una abeja deja miel. */
    public synchronized void depositar() throws InterruptedException {
        while (miel == capacidad) {
            wait();
        }
        if (++miel == capacidad) {
            notifyAll();
        }
    }

    /** El oso duerme hasta que está lleno. */
    public synchronized void esperarLleno() throws InterruptedException {
        while (miel < capacidad) {
            wait();
        }
    }

    /** El oso vacía el panal. */
    public synchronized void vaciar() {
        miel = 0;
        festines++;
        notifyAll();
    }

    /** Espera a que el oso acabe si el panal quedó lleno. */
    public synchronized void esperarOso() throws InterruptedException {
        while (miel == capacidad) {
            wait();
        }
    }

    /** Veces que ha comido. */
    public synchronized int getFestines() {
        return festines;
    }
}
