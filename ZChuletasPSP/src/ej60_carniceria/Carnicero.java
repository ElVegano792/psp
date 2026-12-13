package ej60_carniceria;

/** Hilo del carnicero. */
public class Carnicero implements Runnable {
    private final Turnero turnero;
    private final int total;

    /** Recibe el turnero y cuántos clientes habrá. */
    public Carnicero(Turnero turnero, int total) {
        this.turnero = turnero;
        this.total = total;
    }

    /** Atiende en orden. */
    @Override
    public void run() {
        try {
            for (int n = 0; n < total; n++) {
                turnero.llamar(n);
                Thread.sleep(20 + (int) (Math.random() * 20));
                turnero.servir(n);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
