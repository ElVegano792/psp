package ej66_montacargas;

/** Monitor del montacargas. */
public class Montacargas {
    private int cajas = 0;
    private int porCargar;
    private boolean abajo = true;

    /** Recibe el total de cajas. */
    public Montacargas(int total) {
        porCargar = total;
    }

    /** Mete una caja cuando esté abajo y con sitio. */
    public synchronized void cargar() throws InterruptedException {
        while (!abajo || cajas == 3) {
            wait();
        }
        cajas++;
        porCargar--;
        notifyAll();
    }

    /** Espera a llenarse y arranca; false si ya no queda nada. */
    public synchronized boolean partir() throws InterruptedException {
        while (cajas < 3 && porCargar > 0) {
            wait();
        }
        if (cajas == 0) {
            return false;
        }
        abajo = false;
        return true;
    }

    /** Vuelve vacío a la planta baja. */
    public synchronized void volver() {
        cajas = 0;
        abajo = true;
        notifyAll();
    }
}
