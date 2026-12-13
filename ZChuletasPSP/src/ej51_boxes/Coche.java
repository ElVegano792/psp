package ej51_boxes;

import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;

/** Un coche de carreras. */
public class Coche extends Thread {

    private final Semaphore boxes;
    private final Podio podio;
    private long esperado = 0;

    /** Pone nombre al hilo y recibe los recursos compartidos. */
    public Coche(String nombre, Semaphore boxes, Podio podio) {
        super(nombre);
        this.boxes = boxes;
        this.podio = podio;
    }

    /** Da las 10 vueltas, parando en boxes tras la 3 y la 7. */
    @Override
    public void run() {
        try {
            for (int vuelta = 1; vuelta <= 10; vuelta++) {
                sleep(ThreadLocalRandom.current().nextInt(80, 121));
                if (vuelta == 3 || vuelta == 7) {
                    cambiarRuedas();
                }
            }
            podio.cruzarMeta(getName());
        } catch (InterruptedException e) {
            interrupt();
        }
    }

    /** Espera un equipo libre, cambia ruedas y lo libera. */
    private void cambiarRuedas() throws InterruptedException {
        long antes = System.currentTimeMillis();
        boxes.acquire();
        try {
            esperado += System.currentTimeMillis() - antes;
            System.out.println(getName() + " en boxes");
            sleep(ThreadLocalRandom.current().nextInt(30, 61));
        } finally {
            boxes.release();
        }
    }

    /** Devuelve los milisegundos esperando en boxes. */
    public long getEsperado() {
        return esperado;
    }
}
