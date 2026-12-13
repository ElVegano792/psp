package ej64_lecheria;

/** Monitor del tanque. */
public class Tanque {
    private int litros = 0;
    private int ganaderos;

    /** Recibe cuántos ganaderos hay. */
    public Tanque(int ganaderos) {
        this.ganaderos = ganaderos;
    }

    /** Vierte 20 litros si caben. */
    public synchronized void verter() throws InterruptedException {
        while (litros + 20 > 200) {
            wait();
        }
        litros += 20;
        notifyAll();
    }

    /** Espera a que se llene (o a que acaben) y devuelve lo que carga. */
    public synchronized int vaciar() throws InterruptedException {
        while (litros < 200 && ganaderos > 0) {
            wait();
        }
        int carga = litros;
        litros = 0;
        notifyAll();
        return carga;
    }

    /** Un ganadero termina. */
    public synchronized void terminar() {
        ganaderos--;
        notifyAll();
    }
}
