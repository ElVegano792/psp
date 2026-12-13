package ej54_juguetes;

/** Hilo consumidor. */
public class Rey implements Runnable {

    private final String nombre;
    private final Saco saco;
    private volatile int entregados = 0; // lo lee el reloj mientras el rey trabaja

    /** Recibe el nombre y el saco. */
    public Rey(String nombre, Saco saco) {
        this.nombre = nombre;
        this.saco = saco;
    }

    /** Reparte hasta que lo interrumpen. */
    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                saco.sacar();
                Thread.sleep(50 + (int) (Math.random() * 70));
                entregados++;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Devuelve el nombre. */
    public String getNombre() {
        return nombre;
    }

    /** Devuelve los juguetes entregados. */
    public int getEntregados() {
        return entregados;
    }
}
