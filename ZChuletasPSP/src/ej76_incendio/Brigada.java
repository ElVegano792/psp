package ej76_incendio;

/** Hilo de una brigada. */
public class Brigada implements Runnable {
    private final Fuego fuego;

    /** Recibe el fuego. */
    public Brigada(Fuego fuego) {
        this.fuego = fuego;
    }

    /** Ataca mientras haya fuego. */
    @Override
    public void run() {
        try {
            while (fuego.activo()) {
                Thread.sleep(30);
                fuego.atacar(10);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
