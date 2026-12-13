package ej59_vendimia;

/** Monitor que además lleva la contabilidad. */
public class Remolque {
    private int cestos = 0;
    private int recogidos = 0;
    private int sacados = 0;

    /** Deja un cesto. */
    public synchronized void dejar() throws InterruptedException {
        while (cestos == 6) {
            wait();
        }
        cestos++;
        recogidos++;
        notifyAll();
    }

    /** Coge un cesto. */
    public synchronized void coger() throws InterruptedException {
        while (cestos == 0) {
            wait();
        }
        cestos--;
        sacados++;
        notifyAll();
    }

    /** Muestra el balance. */
    public synchronized void informe() {
        System.out.println("Recogidos " + recogidos + ", a pisar " + sacados + ", en el remolque " + cestos);
        System.out.println("Cuadra: " + (recogidos == sacados + cestos));
    }
}
