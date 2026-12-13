package ej60_carniceria;

import java.util.concurrent.Semaphore;

/** Reparte números y guarda un semáforo para cada uno. */
public class Turnero {
    private final Semaphore[] llamada;
    private final Semaphore[] servido;
    private final Semaphore cogidos = new Semaphore(0);
    private int siguiente = 0;

    /** Crea los semáforos, todos a cero. */
    public Turnero(int clientes) {
        llamada = new Semaphore[clientes];
        servido = new Semaphore[clientes];
        for (int i = 0; i < clientes; i++) {
            llamada[i] = new Semaphore(0);
            servido[i] = new Semaphore(0);
        }
    }

    /** Entrega el siguiente número. */
    public synchronized int cogerNumero() {
        cogidos.release();
        return siguiente++;
    }

    /** El cliente espera a que lo llamen y a que le sirvan. */
    public void esperar(int n) throws InterruptedException {
        llamada[n].acquire();
        servido[n].acquire();
    }

    /** El carnicero llama al número n (esperando a que alguien lo tenga). */
    public void llamar(int n) throws InterruptedException {
        cogidos.acquire();
        llamada[n].release();
    }

    /** El carnicero entrega el pedido. */
    public void servir(int n) {
        servido[n].release();
    }
}
