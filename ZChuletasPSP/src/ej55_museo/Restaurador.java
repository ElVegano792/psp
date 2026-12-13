package ej55_museo;

/** Hilo del restaurador. */
public class Restaurador implements Runnable {

    private final Cuadro cuadro;

    /** Recibe el cuadro. */
    public Restaurador(Cuadro cuadro) {
        this.cuadro = cuadro;
    }

    /** Hace 3 revisiones. */
    @Override
    public void run() {
        try {
            for (int i = 0; i < 3; i++) {
                Thread.sleep(80);
                cuadro.empezarRevision();
                System.out.println("Revisando el cuadro");
                Thread.sleep(60);
                cuadro.terminarRevision();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
