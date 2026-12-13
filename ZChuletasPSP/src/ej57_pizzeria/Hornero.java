package ej57_pizzeria;

/** Hilo consumidor que sabe cuántas pizzas habrá en total. */
public class Hornero implements Runnable {
    private final Horno horno;
    private final int total;    // 20: las que harán entre los dos pizzeros
    private int sacadas = 0;    // solo la toca este hilo: no necesita protección

    /** Recibe el horno y el total esperado. */
    public Hornero(Horno horno, int total) {
        this.horno = horno;
        this.total = total;
    }

    /** Saca todas las pizzas. */
    @Override
    public void run() {
        try {
            // Condición de final: cuando lleve 20, ya no vendrán más y me voy.
            // Sin ella me quedaría esperando para siempre en un horno vacío.
            while (sacadas < total) {
                horno.sacar();      // 1) cojo una pizza (espero si no hay)
                Thread.sleep(30);   // 2) la corto (el hueco ya está libre para otra)
                sacadas++;          // 3) la apunto
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Pizzas sacadas (el main lo lee cuando este hilo ya ha terminado). */
    public int getSacadas() {
        return sacadas;
    }
}
