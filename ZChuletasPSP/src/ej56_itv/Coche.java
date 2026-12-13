package ej56_itv;

/** Hilo de un coche. */
public class Coche extends Thread {
    private final Estacion estacion;
    private boolean revisado = false;
    private boolean apto = false;

    /** Recibe su número y la estación. */
    public Coche(int numero, Estacion estacion) {
        super("Coche " + numero);
        this.estacion = estacion;
    }

    /** Llega y espera a pasar la inspección. */
    @Override
    public void run() {
        try {
            sleep((int) (Math.random() * 200));
            estacion.pasar(this);
            System.out.println(getName() + (apto ? " APTO" : " NO APTO"));
        } catch (InterruptedException e) {
            interrupt();
        }
    }

    /** Guarda el resultado (lo llama la estación dentro de su monitor). */
    public void anotar(boolean resultado) {
        apto = resultado;
        revisado = true;
    }

    /** Indica si ya lo han revisado. */
    public boolean revisado() {
        return revisado;
    }

    /** Indica si ha aprobado. */
    public boolean aprobo() {
        return apto;
    }
}
