package ej57_pizzeria;

/** Hilo productor. */
public class Pizzero implements Runnable {
    private final Horno horno;   // compartido con el otro pizzero y el hornero
    private final int cantidad;  // cuántas pizzas tengo que hacer

    /** Recibe el horno y cuántas pizzas hace. */
    public Pizzero(Horno horno, int cantidad) {
        this.horno = horno;
        this.cantidad = cantidad;
    }

    /** Prepara y mete pizzas. */
    @Override
    public void run() {
        try {
            // Una vuelta por pizza.
            for (int i = 0; i < cantidad; i++) {
                // 1) Preparo la pizza (20 a 49 ms). Todavía no toco el horno.
                Thread.sleep(20 + (int) (Math.random() * 30));
                // 2) La meto. Si el horno está lleno, me quedo parado dentro de meter().
                horno.meter();
            }
            // Al salir del bucle, run() acaba y el hilo termina.
        } catch (InterruptedException e) {
            // Me han interrumpido mientras dormía o esperaba: dejo la marca y salgo.
            Thread.currentThread().interrupt();
        }
    }
}
