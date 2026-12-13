package ej64_lecheria;

/** Hilo consumidor. */
public class Camion implements Runnable {
    private final Tanque tanque;
    private int viajes = 0;
    private int litros = 0;

    /** Recibe el tanque. */
    public Camion(Tanque tanque) {
        this.tanque = tanque;
    }

    /** Carga hasta que una carga sale vacía. */
    @Override
    public void run() {
        try {
            int carga;
            while ((carga = tanque.vaciar()) > 0) {
                Thread.sleep(100);
                viajes++;
                litros += carga;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Viajes hechos. */
    public int getViajes() {
        return viajes;
    }

    /** Litros transportados. */
    public int getLitros() {
        return litros;
    }
}
