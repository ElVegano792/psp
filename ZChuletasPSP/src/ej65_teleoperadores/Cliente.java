package ej65_teleoperadores;

/** Hilo de un cliente. */
public class Cliente implements Runnable {
    private final int id;
    private final Centralita centralita;

    /** Recibe su número y la centralita. */
    public Cliente(int id, Centralita centralita) {
        this.id = id;
        this.centralita = centralita;
    }

    /** Llama, y si le cogen, habla. */
    @Override
    public void run() {
        try {
            Thread.sleep((int) (Math.random() * 300));
            if (centralita.llamar(200)) {
                Thread.sleep(80 + (int) (Math.random() * 70));
                centralita.colgar();
            } else {
                System.out.println("Cliente " + id + " cuelga");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
