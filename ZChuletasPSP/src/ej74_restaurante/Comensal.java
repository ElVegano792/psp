package ej74_restaurante;

/** Hilo de un comensal. */
public class Comensal implements Runnable {
    private final int id;
    private final Sala sala;

    /** Recibe su número y la sala. */
    public Comensal(int id, Sala sala) {
        this.id = id;
        this.sala = sala;
    }

    /** Se sienta, pide, come y se va. */
    @Override
    public void run() {
        try {
            sala.mesas.acquire();
            Comanda comanda = new Comanda(id);
            sala.pedir(comanda);
            comanda.lista.acquire();
            Thread.sleep(50);
            System.out.println("Comensal " + id + " ha terminado");
            sala.mesas.release();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
