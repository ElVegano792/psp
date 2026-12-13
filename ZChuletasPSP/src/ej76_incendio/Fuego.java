package ej76_incendio;

/** Estado del incendio. */
public class Fuego {
    private int intensidad;

    /** Intensidad inicial. */
    public Fuego(int intensidad) {
        this.intensidad = intensidad;
    }

    /** Reduce el fuego sin bajar de 0. */
    public synchronized void atacar(int puntos) {
        intensidad = Math.max(0, intensidad - puntos);
    }

    /** Indica si sigue ardiendo. */
    public synchronized boolean activo() {
        return intensidad > 0;
    }

    /** Intensidad actual. */
    public synchronized int getIntensidad() {
        return intensidad;
    }
}
