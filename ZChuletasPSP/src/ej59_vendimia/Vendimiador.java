package ej59_vendimia;

/** Hilo productor. */
public class Vendimiador implements Runnable {
    private final Remolque remolque;

    /** Recibe el remolque. */
    public Vendimiador(Remolque remolque) {
        this.remolque = remolque;
    }

    /** Trabaja hasta que lo interrumpen. */
    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                Thread.sleep(30 + (int) (Math.random() * 50));
                remolque.dejar();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
