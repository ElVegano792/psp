package ej55_museo;

/** Hilo de un visitante. */
public class Visitante implements Runnable {

    private final Museo museo;
    private final Cuadro cuadro;

    /** Recibe el museo y el cuadro. */
    public Visitante(Museo museo, Cuadro cuadro) {
        this.museo = museo;
        this.cuadro = cuadro;
    }

    /** Entra, mira el cuadro y sale. */
    @Override
    public void run() {
        try {
            Thread.sleep((int) (Math.random() * 300));
            museo.entrar();
            cuadro.acercarse();
            Thread.sleep(20 + (int) (Math.random() * 30));
            cuadro.apartarse();
            museo.salir();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
