package ej56_itv;

/** Hilo de una línea de inspección. */
public class Inspector extends Thread {
    private final Estacion estacion;
    private int revisados = 0;

    /** Recibe la estación. */
    public Inspector(Estacion estacion) {
        this.estacion = estacion;
    }

    /** Revisa coches hasta el cierre. */
    @Override
    public void run() {
        try {
            Coche c;
            while ((c = estacion.siguiente()) != null) {
                sleep(40 + (int) (Math.random() * 50));
                estacion.resultado(c, Math.random() >= 0.25);
                revisados++;
            }
        } catch (InterruptedException e) {
            interrupt();
        }
    }

    /** Coches revisados. */
    public int getRevisados() {
        return revisados;
    }
}
