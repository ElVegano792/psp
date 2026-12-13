package ej66_montacargas;

/** Hilo de un mozo. */
public class Mozo extends Thread {
    private final Montacargas m;

    /** Recibe el montacargas. */
    public Mozo(Montacargas m) {
        this.m = m;
    }

    /** Lleva 4 cajas. */
    @Override
    public void run() {
        try {
            for (int i = 0; i < 4; i++) {
                sleep(10 + (int) (Math.random() * 30));
                m.cargar();
            }
        } catch (InterruptedException e) {
            interrupt();
        }
    }
}
