package apuntes1_hilos;

/** Plantilla de hilo heredando de Thread. */
public class HiloThread extends Thread {
    /** El nombre se guarda en el propio Thread y se lee con getName(). */
    public HiloThread(String nombre) {
        super(nombre);
    }

    /** Lo que hace el hilo. */
    @Override
    public void run() {
        System.out.println("Soy " + getName() + " con prioridad " + getPriority());
    }
}
