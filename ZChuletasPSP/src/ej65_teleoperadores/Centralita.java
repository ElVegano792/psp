package ej65_teleoperadores;

/** Monitor con espera limitada. */
public class Centralita {
    private int libres;
    private int atendidas = 0;
    private int perdidas = 0;

    /** Recibe los operadores. */
    public Centralita(int operadores) {
        libres = operadores;
    }

    /** Espera un operador como mucho maximo ms; false si se cansa. */
    public synchronized boolean llamar(long maximo) throws InterruptedException {
        long limite = System.currentTimeMillis() + maximo;
        while (libres == 0) {
            long queda = limite - System.currentTimeMillis();
            if (queda <= 0) { // nunca wait(0): esperaría para siempre
                perdidas++;
                return false;
            }
            wait(queda);
        }
        libres--;
        return true;
    }

    /** Termina la llamada. */
    public synchronized void colgar() {
        libres++;
        atendidas++;
        notifyAll();
    }

    /** Llamadas atendidas. */
    public synchronized int getAtendidas() {
        return atendidas;
    }

    /** Llamadas perdidas. */
    public synchronized int getPerdidas() {
        return perdidas;
    }
}
