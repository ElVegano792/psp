package ej68_abejas;

/** Hilo de una abeja. */
public class Abeja implements Runnable {
    private final Panal panal;

    /** Recibe el panal. */
    public Abeja(Panal panal) {
        this.panal = panal;
    }

    /** Hace 10 viajes. */
    @Override
    public void run() {
        try {
            for (int i = 0; i < 10; i++) {
                Thread.sleep(5 + (int) (Math.random() * 20));
                panal.depositar();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
