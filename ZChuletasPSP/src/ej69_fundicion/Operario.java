package ej69_fundicion;

/** Hilo de un operario. */
public class Operario implements Runnable {
    private final Cadena cadena;
    private final int puesto;
    private final String tarea;

    /** Recibe la cadena, su puesto (0 a 2) y su tarea. */
    public Operario(Cadena cadena, int puesto, String tarea) {
        this.cadena = cadena;
        this.puesto = puesto;
        this.tarea = tarea;
    }

    /** Trabaja en las 6 piezas. */
    @Override
    public void run() {
        try {
            for (int pieza = 1; pieza <= 6; pieza++) {
                cadena.esperar(puesto);
                System.out.println("Pieza " + pieza + ": " + tarea);
                Thread.sleep(20);
                cadena.avanzar();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
