package ej58_teleferico;

/** Hilo que mueve la cabina. */
public class Operario implements Runnable {
    private final Cabina cabina;

    /** Recibe la cabina. */
    public Operario(Cabina cabina) {
        this.cabina = cabina;
    }

    /** Hace viajes mientras haya gente. */
    @Override
    public void run() {
        try {
            while (cabina.cargar()) {
                Thread.sleep(80);
                cabina.vaciar();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
