package ej70_peluqueriacanina;

/** Hilo de un perro. */
public class Perro implements Runnable {
    private final int id;
    private final Local local;

    /** Recibe su número y el local. */
    public Perro(int id, Local local) {
        this.id = id;
        this.local = local;
    }

    /** Baño y corte. */
    @Override
    public void run() {
        try {
            local.baneras.acquire();
            Thread.sleep(40);
            local.mesa.acquire();
            local.baneras.release();
            Thread.sleep(30);
            local.mesa.release();
            local.apuntar(id);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
