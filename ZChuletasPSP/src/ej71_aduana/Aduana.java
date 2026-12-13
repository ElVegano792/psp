package ej71_aduana;

import java.util.concurrent.Semaphore;

/** Prioridad con semáforos y "paso de testigo": quien sale despierta directamente al siguiente. */
public class Aduana {
    private final Semaphore mutex = new Semaphore(1);
    private final Semaphore colaUrgente = new Semaphore(0, true);
    private final Semaphore colaNormal = new Semaphore(0, true);
    private int libres;
    private int urgentesEsperando = 0;
    private int normalesEsperando = 0;
    private int total = 0;

    /** Recibe el número de inspectores. */
    public Aduana(int inspectores) {
        libres = inspectores;
    }

    /** Coge un inspector o se pone en la cola de su tipo. */
    public void entrar(boolean urgente) throws InterruptedException {
        mutex.acquire();
        if (libres > 0 && (urgente || urgentesEsperando == 0)) {
            libres--;
            mutex.release();
            return;
        }
        if (urgente) {
            urgentesEsperando++;
        } else {
            normalesEsperando++;
        }
        mutex.release(); // soltar SIEMPRE antes de bloquearse
        (urgente ? colaUrgente : colaNormal).acquire();
    }

    /** Pasa el inspector a un urgente, si no a un normal, y si no lo deja libre. */
    public void salir() throws InterruptedException {
        mutex.acquire();
        total++;
        if (urgentesEsperando > 0) {
            urgentesEsperando--;
            colaUrgente.release();
        } else if (normalesEsperando > 0) {
            normalesEsperando--;
            colaNormal.release();
        } else {
            libres++;
        }
        mutex.release();
    }

    /** Camiones inspeccionados (se lee cuando ya han terminado todos). */
    public int getTotal() {
        return total;
    }
}
