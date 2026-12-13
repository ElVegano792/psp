package ej71_aduana;

/** Hilo de un camión. */
public class Camion implements Runnable {
    private final int id;
    private final boolean perecedero;
    private final Aduana aduana;

    /** Recibe sus datos y la aduana. */
    public Camion(int id, boolean perecedero, Aduana aduana) {
        this.id = id;
        this.perecedero = perecedero;
        this.aduana = aduana;
    }

    /** Pasa la inspección. */
    @Override
    public void run() {
        try {
            Thread.sleep((int) (Math.random() * 100));
            aduana.entrar(perecedero);
            System.out.println("Inspeccionando " + id + (perecedero ? " (perecedero)" : ""));
            Thread.sleep(50);
            aduana.salir();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
