package ej68_abejas;

/** Hilo del oso. */
public class Oso extends Thread {
    private final Panal panal;

    /** Recibe el panal. */
    public Oso(Panal panal) {
        this.panal = panal;
    }

    /** Come cada vez que se llena. */
    @Override
    public void run() {
        try {
            while (true) {
                panal.esperarLleno();
                sleep(100);
                panal.vaciar();
            }
        } catch (InterruptedException e) {
            interrupt();
        }
    }
}
