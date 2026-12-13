package ej73_drones;

/** Hilo de un dron. */
public class Dron implements Runnable {
    private final int id;
    private final Base base;   // compartida con los otros drones
    private int repartos = 0;  // propio de este dron: no necesita protección

    /** Recibe su número y la base. */
    public Dron(int id, Base base) {
        this.id = id;
        this.base = base;
    }

    /** Reparte mientras haya paquetes. */
    @Override
    public void run() {
        try {
            // Cada vuelta intenta coger un paquete; cuando devuelve false, sale del bucle.
            while (base.cogerPaquete()) {
                Thread.sleep(40 + (int) (Math.random() * 40)); // volando a entregarlo
                repartos++;
                // Resto de dividir entre 2 igual a 0: lleva 2, 4, 6... repartos.
                if (repartos % 2 == 0) {
                    base.recargar(); // puede tener que esperar a que haya cargador
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // dejamos la marca de interrupción y salimos
        }
    }

    /** Número del dron. */
    public int getId() {
        return id;
    }

    /** Paquetes entregados. */
    public int getRepartos() {
        return repartos;
    }
}
