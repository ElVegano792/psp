package ej55_museo;

import java.util.concurrent.Semaphore;

/** Aforo del museo: un semáforo basta porque solo hay que contar. */
public class Museo {

    private final Semaphore aforo;
    private int dentro = 0;
    private int maximo = 0;

    /** Recibe el aforo. */
    public Museo(int capacidad) {
        aforo = new Semaphore(capacidad, true);
    }

    /** Entra cuando haya sitio. */
    public void entrar() throws InterruptedException {
        aforo.acquire();
        contar(1);
    }

    /** Sale y deja sitio. */
    public void salir() {
        contar(-1);
        aforo.release();
    }

    /** El semáforo deja pasar a varios a la vez: el contador necesita synchronized. */
    private synchronized void contar(int cambio) {
        dentro += cambio;
        maximo = Math.max(maximo, dentro);
    }

    /** Devuelve el máximo de personas simultáneas. */
    public synchronized int getMaximo() {
        return maximo;
    }
}
