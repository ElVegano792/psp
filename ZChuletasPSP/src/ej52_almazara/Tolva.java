package ej52_almazara;

/** Recurso compartido protegido con un objeto cerrojo privado. */
public class Tolva {

    private final Object cerrojo = new Object();
    private final int capacidad;
    private int jornaleros;
    private int kilos = 0;
    private int recogidos = 0;

    /** Recibe la capacidad y el número de jornaleros. */
    public Tolva(int capacidad, int jornaleros) {
        this.capacidad = capacidad;
        this.jornaleros = jornaleros;
    }

    /** Vuelca un viaje cuando quepa entero. */
    public void volcar(int carga) throws InterruptedException {
        synchronized (cerrojo) {
            while (kilos + carga > capacidad) {
                cerrojo.wait(); // wait y notifyAll SIEMPRE sobre el mismo objeto del synchronized
            }
            kilos += carga;
            recogidos += carga;
            cerrojo.notifyAll();
        }
    }

    /** Saca 100 kilos para prensar; false si ya no se juntarán. */
    public boolean sacarPrensada() throws InterruptedException {
        synchronized (cerrojo) {
            while (kilos < 100 && jornaleros > 0) {
                cerrojo.wait();
            }
            if (kilos < 100) {
                return false;
            }
            kilos -= 100;
            cerrojo.notifyAll();
            return true;
        }
    }

    /** Un jornalero acaba su turno. */
    public void jornaleroTermina() {
        synchronized (cerrojo) {
            jornaleros--;
            cerrojo.notifyAll();
        }
    }

    /** Devuelve los kilos que quedan. */
    public int getKilos() {
        synchronized (cerrojo) {
            return kilos;
        }
    }

    /** Devuelve el total de kilos volcados. */
    public int getRecogidos() {
        synchronized (cerrojo) {
            return recogidos;
        }
    }
}
