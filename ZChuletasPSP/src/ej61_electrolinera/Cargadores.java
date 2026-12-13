package ej61_electrolinera;

/** Monitor con prioridad. */
public class Cargadores {
    private int libres;
    private int taxisEsperando = 0;
    private int cargas = 0;
    private int energia = 0;

    /** Recibe el número de cargadores. */
    public Cargadores(int numero) {
        libres = numero;
    }

    /** Ocupa un cargador. */
    public synchronized void conectar(boolean taxi) throws InterruptedException {
        if (taxi) {
            taxisEsperando++;
        }
        while (libres == 0 || (!taxi && taxisEsperando > 0)) {
            wait();
        }
        if (taxi) {
            taxisEsperando--;
            notifyAll();
        }
        libres--;
    }

    /** Libera el cargador y anota el consumo. */
    public synchronized void desconectar(int kwh) {
        libres++;
        cargas++;
        energia += kwh;
        notifyAll();
    }

    /** Cargas realizadas. */
    public synchronized int getCargas() {
        return cargas;
    }

    /** Energía servida. */
    public synchronized int getEnergia() {
        return energia;
    }
}
