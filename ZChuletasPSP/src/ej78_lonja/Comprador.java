package ej78_lonja;

/** Hilo de un comprador. */
public class Comprador implements Runnable {
    private final Muelle muelle;
    private final String tipo;
    private final int precio;
    private int cajas = 0;

    /** Recibe el muelle, lo que compra y su precio. */
    public Comprador(Muelle muelle, String tipo, int precio) {
        this.muelle = muelle;
        this.tipo = tipo;
        this.precio = precio;
    }

    /** Compra mientras quede pescado suyo. */
    @Override
    public void run() {
        try {
            while (muelle.comprar(tipo)) {
                cajas++;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Cajas compradas. */
    public int getCajas() {
        return cajas;
    }

    /** Dinero gastado. */
    public int getGasto() {
        return cajas * precio;
    }
}
