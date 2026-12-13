package ej70_peluqueriacanina;

/** Hilo de un perro. */
public class Perro implements Runnable {
    private final int id;
    private final Local local; // compartido por todos

    /** Recibe su número y el local. */
    public Perro(int id, Local local) {
        this.id = id;
        this.local = local;
    }

    /** Baño y corte. */
    @Override
    public void run() {
        try {
            local.baneras.acquire(); // ocupo una bañera (o espero si las 2 están llenas)
            Thread.sleep(40);        // me bañan
            local.mesa.acquire();    // pido la mesa SIN soltar la bañera: si está ocupada, espero dentro
            local.baneras.release(); // ya tengo mesa: ahora sí dejo la bañera a otro perro
            Thread.sleep(30);        // me cortan el pelo
            local.mesa.release();    // dejo la mesa al siguiente
            local.apuntar(id);       // me apunto en la lista de terminados
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // dejamos la marca de interrupción y salimos
        }
    }
}
