package ej62_grua;

/** Hilo de una cuadrilla. */
public class Cuadrilla extends Thread {
    private final Grua grua;
    private final int numero;

    /** Recibe su número y la grúa. */
    public Cuadrilla(int numero, Grua grua) {
        this.numero = numero;
        this.grua = grua;
    }

    /** Levanta 5 plantas. */
    @Override
    public void run() {
        try {
            for (int planta = 1; planta <= 5; planta++) {
                grua.usar("Cuadrilla " + numero + " sube material, planta " + planta);
                sleep(50);
                grua.usar("Cuadrilla " + numero + " coloca vigas, planta " + planta);
            }
        } catch (InterruptedException e) {
            interrupt();
        }
    }
}
