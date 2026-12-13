package ej78_lonja;

/** Hilo de un barco. */
public class Barco implements Runnable {
    private final Muelle muelle;

    /** Recibe el muelle. */
    public Barco(Muelle muelle) {
        this.muelle = muelle;
    }

    /** Descarga 6 cajas. */
    @Override
    public void run() {
        try {
            for (int i = 0; i < 6; i++) {
                Thread.sleep(30 + (int) (Math.random() * 30));
                muelle.descargar(Math.random() < 0.5 ? "merluza" : "sardina");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            muelle.zarpar();
        }
    }
}
