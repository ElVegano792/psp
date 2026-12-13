package ej62_grua;

/** Hilo de una cuadrilla. */
public class Cuadrilla extends Thread {
    private final Grua grua; // la grúa compartida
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
                // 1) Pide la grúa, la usa 30 ms y la suelta.
                grua.usar("Cuadrilla " + numero + " sube material, planta " + planta);
                // 2) Fragua SIN la grúa: mientras, otra cuadrilla puede usarla.
                sleep(50);
                // 3) Vuelve a pedirla (se pone otra vez al final de la cola).
                grua.usar("Cuadrilla " + numero + " coloca vigas, planta " + planta);
            }
        } catch (InterruptedException e) {
            interrupt(); // nos han interrumpido: dejamos la marca y el hilo termina
        }
    }
}
