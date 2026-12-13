package ej58_teleferico;

/** Hilo de un pasajero. */
public class Pasajero implements Runnable {
    private final Cabina cabina;
    private final int peso;

    /** Recibe la cabina y su peso. */
    public Pasajero(Cabina cabina, int peso) {
        this.cabina = cabina;
        this.peso = peso;
    }

    /** Llega y sube. */
    @Override
    public void run() {
        try {
            Thread.sleep((int) (Math.random() * 200));
            cabina.subir(peso);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
