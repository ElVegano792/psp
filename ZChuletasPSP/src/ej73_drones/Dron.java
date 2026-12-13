package ej73_drones;

/** Hilo de un dron. */
public class Dron implements Runnable {
    private final int id;
    private final Base base;
    private int repartos = 0;

    /** Recibe su número y la base. */
    public Dron(int id, Base base) {
        this.id = id;
        this.base = base;
    }

    /** Reparte mientras haya paquetes. */
    @Override
    public void run() {
        try {
            while (base.cogerPaquete()) {
                Thread.sleep(40 + (int) (Math.random() * 40));
                repartos++;
                if (repartos % 2 == 0) {
                    base.recargar();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Número del dron. */
    public int getId() {
        return id;
    }

    /** Paquetes entregados. */
    public int getRepartos() {
        return repartos;
    }
}
