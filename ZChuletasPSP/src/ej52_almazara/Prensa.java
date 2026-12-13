package ej52_almazara;

/** Hilo consumidor. */
public class Prensa implements Runnable {

    private final Tolva tolva;
    private int litros = 0;

    /** Recibe la tolva. */
    public Prensa(Tolva tolva) {
        this.tolva = tolva;
    }

    /** Prensa mientras se puedan juntar 100 kilos. */
    @Override
    public void run() {
        try {
            while (tolva.sacarPrensada()) {
                Thread.sleep(60);
                litros += 20;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Devuelve los litros producidos. */
    public int getLitros() {
        return litros;
    }
}
