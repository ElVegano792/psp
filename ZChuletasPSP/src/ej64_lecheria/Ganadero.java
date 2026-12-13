package ej64_lecheria;

/** Hilo productor. */
public class Ganadero implements Runnable {
    private final Tanque tanque;

    /** Recibe el tanque. */
    public Ganadero(Tanque tanque) {
        this.tanque = tanque;
    }

    /** Ordeña 6 veces. */
    @Override
    public void run() {
        try {
            for (int i = 0; i < 6; i++) {
                Thread.sleep(30 + (int) (Math.random() * 40));
                tanque.verter();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            tanque.terminar();
        }
    }
}
