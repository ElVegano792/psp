package ej79_radio;

/** Hilo de un oyente. */
public class Oyente implements Runnable {
    private final int id;
    private final Programa programa;

    /** Recibe su número y el programa. */
    public Oyente(int id, Programa programa) {
        this.id = id;
        this.programa = programa;
    }

    /** Llama y, si entra, responde. */
    @Override
    public void run() {
        try {
            Thread.sleep((int) (Math.random() * 50));
            if (programa.llamar()) {
                programa.esperarPregunta();
                Thread.sleep((int) (Math.random() * 50));
                programa.responder(id);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
