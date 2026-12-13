package ej67_cine;

/** Hilo de un espectador. */
public class Espectador implements Runnable {
    private final Cine cine;

    /** Recibe el cine. */
    public Espectador(Cine cine) {
        this.cine = cine;
    }

    /** Compra, se sienta y ve la película. */
    @Override
    public void run() {
        try {
            boolean entra = cine.comprar();
            cine.listos.release(); // entre o no, avisa de que ya ha decidido
            if (entra) {
                cine.fin.acquire();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
