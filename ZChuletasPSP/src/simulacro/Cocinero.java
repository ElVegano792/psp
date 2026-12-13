package simulacro;

public class Cocinero extends Thread {
    private Mostrador mostrador;

    public Cocinero(Mostrador mostrador) {
        this.mostrador = mostrador;
    }

    @Override
    public void run() {
        try {
            while (true) {
                // HUECO 1: dormir entre 60 y 100 ms
            	Thread.sleep(60 + (int) (Math.random() * 41));
                // HUECO 2: poner la hamburguesa en el mostrador
            	mostrador.poner();
            }
        } catch (InterruptedException e) {
            interrupt();
        }
    }
}