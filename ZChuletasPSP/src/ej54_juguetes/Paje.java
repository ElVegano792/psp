package ej54_juguetes;

/** Hilo productor. */
public class Paje implements Runnable {

    private final Saco saco;
    private int fabricados = 0;

    /** Recibe el saco. */
    public Paje(Saco saco) {
        this.saco = saco;
    }

    /** Fabrica hasta que lo interrumpen. */
    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                Thread.sleep(30 + (int) (Math.random() * 40));
                saco.meter();
                fabricados++;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // ha amanecido
        }
    }

    /** Devuelve los juguetes fabricados. */
    public int getFabricados() {
        return fabricados;
    }
}
