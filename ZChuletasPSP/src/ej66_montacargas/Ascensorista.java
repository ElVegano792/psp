package ej66_montacargas;

/** Hilo que mueve el montacargas. */
public class Ascensorista extends Thread {
    private final Montacargas m;
    private int subidas = 0;

    /** Recibe el montacargas. */
    public Ascensorista(Montacargas m) {
        this.m = m;
    }

    /** Sube mientras haya carga. */
    @Override
    public void run() {
        try {
            while (m.partir()) {
                sleep(60);
                subidas++;
                m.volver();
            }
        } catch (InterruptedException e) {
            interrupt();
        }
    }

    /** Subidas realizadas. */
    public int getSubidas() {
        return subidas;
    }
}
