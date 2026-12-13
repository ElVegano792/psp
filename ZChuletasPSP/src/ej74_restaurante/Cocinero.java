package ej74_restaurante;

/** Hilo del cocinero. */
public class Cocinero implements Runnable {
    private final Sala sala;

    /** Recibe la sala. */
    public Cocinero(Sala sala) {
        this.sala = sala;
    }

    /** Cocina hasta que lo interrumpen. */
    @Override
    public void run() {
        try {
            while (true) {
                Comanda c = sala.siguiente();
                Thread.sleep(30);
                c.lista.release();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
