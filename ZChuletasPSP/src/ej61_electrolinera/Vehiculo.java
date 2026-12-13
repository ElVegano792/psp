package ej61_electrolinera;

/** Hilo de un vehículo. */
public class Vehiculo implements Runnable {
    private final Cargadores cargadores;
    private final boolean taxi;

    /** Recibe los cargadores y el tipo. */
    public Vehiculo(Cargadores cargadores, boolean taxi) {
        this.cargadores = cargadores;
        this.taxi = taxi;
    }

    /** Carga una vez. */
    @Override
    public void run() {
        try {
            Thread.sleep((int) (Math.random() * 150));
            cargadores.conectar(taxi);
            Thread.sleep(taxi ? 60 : 100);
            cargadores.desconectar(taxi ? 25 : 40);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
