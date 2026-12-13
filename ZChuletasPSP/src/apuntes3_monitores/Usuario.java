package apuntes3_monitores;

/** Hilo que usa el recurso. */
public class Usuario implements Runnable {
    private final int id;
    private final Recurso recurso;

    /** Recibe su número y el monitor compartido. */
    public Usuario(int id, Recurso recurso) {
        this.id = id;
        this.recurso = recurso;
    }

    /** Coger, usar (fuera del monitor) y soltar. */
    @Override
    public void run() {
        try {
            recurso.coger();
            System.out.println("Usuario " + id + " dentro");
            Thread.sleep(50);   // el sleep va aquí, NO dentro de coger()
            recurso.soltar();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
