package ej59_vendimia;

/** Hilo consumidor. */
public class Pisador implements Runnable {
    private final Remolque remolque;

    /** Recibe el remolque. */
    public Pisador(Remolque remolque) {
        this.remolque = remolque;
    }

    /** Pisa hasta que lo interrumpen. */
    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                remolque.coger();
                Thread.sleep(90);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
