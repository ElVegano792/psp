package ej77_escaperoom;

/** Hilo de un jugador. */
public class Jugador implements Runnable {
    private final Sala sala;

    /** Recibe la sala. */
    public Jugador(Sala sala) {
        this.sala = sala;
    }

    /** Llega, juega y sale. */
    @Override
    public void run() {
        try {
            Thread.sleep((int) (Math.random() * 100));
            sala.entrar();
            Thread.sleep(100);
            sala.salir();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
