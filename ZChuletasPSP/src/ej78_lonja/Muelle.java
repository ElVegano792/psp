package ej78_lonja;

import java.util.ArrayList;
import java.util.List;

/** Monitor con cajas de dos tipos. */
public class Muelle {
    private final List<String> cajas = new ArrayList<>();
    private int barcos;

    /** Recibe cuántos barcos hay. */
    public Muelle(int barcos) {
        this.barcos = barcos;
    }

    /** Deja una caja. */
    public synchronized void descargar(String tipo) throws InterruptedException {
        while (cajas.size() == 5) {
            wait();
        }
        cajas.add(tipo);
        notifyAll();
    }

    /** Compra una caja del tipo pedido; false si ya no habrá. */
    public synchronized boolean comprar(String tipo) throws InterruptedException {
        while (!cajas.contains(tipo) && barcos > 0) {
            wait();
        }
        boolean comprada = cajas.remove(tipo);
        notifyAll();
        return comprada;
    }

    /** Un barco termina. */
    public synchronized void zarpar() {
        barcos--;
        notifyAll();
    }
}
