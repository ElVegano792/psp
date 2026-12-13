package ej60_carniceria;

/** Hilo de un cliente. */
public class Cliente implements Runnable {
    private final Turnero turnero;
    private final int id;

    /** Recibe el turnero y su identificador. */
    public Cliente(Turnero turnero, int id) {
        this.turnero = turnero;
        this.id = id;
    }

    /** Coge número y espera. */
    @Override
    public void run() {
        try {
            Thread.sleep((int) (Math.random() * 100));
            int n = turnero.cogerNumero();
            turnero.esperar(n);
            System.out.println("Cliente " + id + " servido con el número " + (n + 1));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
