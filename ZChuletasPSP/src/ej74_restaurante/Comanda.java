package ej74_restaurante;

import java.util.concurrent.Semaphore;

/** Un pedido con su aviso de "plato listo". */
public class Comanda {
    public final int cliente;
    public final Semaphore lista = new Semaphore(0);

    /** Crea el pedido. */
    public Comanda(int cliente) {
        this.cliente = cliente;
    }
}
