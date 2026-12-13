package apuntes1_hilos;

/** Plantilla de tarea con Runnable, lista para copiar. */
public class TareaRunnable implements Runnable {
    private final String nombre; // datos propios de cada tarea

    /** Aquí se reciben los datos y los objetos compartidos. */
    public TareaRunnable(String nombre) {
        this.nombre = nombre;
    }

    /** run() no puede lanzar InterruptedException: hay que capturarla dentro. */
    @Override
    public void run() {
        try {
            for (int i = 1; i <= 3; i++) {
                Utilidades.dormir(10, 50); // simula que está trabajando
                System.out.println(nombre + " paso " + i);
            }
        } catch (InterruptedException e) {
            // Alguien llamó a interrupt(): recuperamos la marca y terminamos.
            Thread.currentThread().interrupt();
        }
    }
}
