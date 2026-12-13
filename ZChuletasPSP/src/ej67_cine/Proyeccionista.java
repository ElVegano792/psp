package ej67_cine;

/** Hilo que pone la película. */
public class Proyeccionista implements Runnable {
    private final Cine cine;
    private final int publico;

    /** Recibe el cine y cuánta gente viene. */
    public Proyeccionista(Cine cine, int publico) {
        this.cine = cine;
        this.publico = publico;
    }

    /** Espera a todos, proyecta y despide. */
    @Override
    public void run() {
        try {
            cine.listos.acquire(publico);
            System.out.println("Empieza la película");
            Thread.sleep(100);
            cine.fin.release(cine.getVendidas());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
