package ej57_pizzeria;

/** Hilo productor. */
public class Pizzero implements Runnable {
    private final Horno horno;
    private final int cantidad;

    /** Recibe el horno y cuántas pizzas hace. */
    public Pizzero(Horno horno, int cantidad) {
        this.horno = horno;
        this.cantidad = cantidad;
    }

    /** Prepara y mete pizzas. */
    @Override
    public void run() {
        try {
            for (int i = 0; i < cantidad; i++) {
                Thread.sleep(20 + (int) (Math.random() * 30));
                horno.meter();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
