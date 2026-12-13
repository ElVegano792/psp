package ej79_radio;

import java.util.concurrent.Semaphore;

/** Una ronda del concurso. */
public class Programa {
    private final Semaphore lineas = new Semaphore(3);
    private final Semaphore enEspera = new Semaphore(0);
    private final Semaphore pregunta = new Semaphore(0);
    private int ganador = -1;

    /** Intenta entrar en antena. */
    public boolean llamar() {
        return lineas.tryAcquire();
    }

    /** El oyente avisa de que está en línea y espera la pregunta. */
    public void esperarPregunta() throws InterruptedException {
        enEspera.release();
        pregunta.acquire();
    }

    /** El locutor espera 3 oyentes y pregunta. */
    public void preguntar() throws InterruptedException {
        enEspera.acquire(3);
        pregunta.release(3);
    }

    /** Solo la primera respuesta cuenta. */
    public synchronized void responder(int oyente) {
        if (ganador == -1) {
            ganador = oyente;
        }
    }

    /** Ganador de la ronda. */
    public synchronized int getGanador() {
        return ganador;
    }
}
