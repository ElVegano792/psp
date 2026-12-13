package ej63_autosdechoque;

/** Hilo de un niño. */
public class Nino implements Runnable {
    private final Pista pista;

    /** Recibe la pista. */
    public Nino(Pista pista) {
        this.pista = pista;
    }

    /** Monta una vez. */
    @Override
    public void run() {
        try {
            pista.subir();
            Thread.sleep(100);
            pista.bajar();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
