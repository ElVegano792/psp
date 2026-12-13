package ej55_museo;

/** Monitor del cuadro. */
public class Cuadro {

    private final int capacidad;
    private int mirando = 0;
    private int maximo = 0;
    private int revisiones = 0;
    private boolean restauradorPresente = false;

    /** Recibe cuántos caben delante. */
    public Cuadro(int capacidad) {
        this.capacidad = capacidad;
    }

    /** Un visitante se acerca. */
    public synchronized void acercarse() throws InterruptedException {
        while (restauradorPresente || mirando == capacidad) {
            wait();
        }
        mirando++;
        maximo = Math.max(maximo, mirando);
    }

    /** Un visitante se aparta. */
    public synchronized void apartarse() {
        mirando--;
        notifyAll();
    }

    /** El restaurador corta el paso y espera a que no quede nadie. */
    public synchronized void empezarRevision() throws InterruptedException {
        restauradorPresente = true;
        while (mirando > 0) {
            wait();
        }
    }

    /** El restaurador termina. */
    public synchronized void terminarRevision() {
        restauradorPresente = false;
        revisiones++;
        notifyAll();
    }

    /** Devuelve el máximo de personas mirando. */
    public synchronized int getMaximo() {
        return maximo;
    }

    /** Devuelve las revisiones hechas. */
    public synchronized int getRevisiones() {
        return revisiones;
    }
}
