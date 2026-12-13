package ej57_pizzeria;

/** Hilo consumidor que sabe cuántas pizzas habrá en total. */
public class Hornero implements Runnable {
    private final Horno horno;
    private final int total;
    private int sacadas = 0;

    /** Recibe el horno y el total esperado. */
    public Hornero(Horno horno, int total) {
        this.horno = horno;
        this.total = total;
    }

    /** Saca todas las pizzas. */
    @Override
    public void run() {
        try {
            while (sacadas < total) {
                horno.sacar();
                Thread.sleep(30);
                sacadas++;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Pizzas sacadas. */
    public int getSacadas() {
        return sacadas;
    }
}
