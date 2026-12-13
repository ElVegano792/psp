package ej80_simulacro_hospital;

import java.util.ArrayDeque;
import java.util.Queue;

/** Monitor de los boxes. */
public class Urgencias {
    private int boxesLibres;
    private int gravesFuera = 0;
    private int curados = 0;
    private boolean cerrado = false;
    private final Queue<Paciente> enBox = new ArrayDeque<>();

    /** Recibe el número de boxes. */
    public Urgencias(int boxes) {
        boxesLibres = boxes;
    }

    /** El paciente ocupa un box, espera a ser atendido y lo libera. */
    public synchronized void ingresar(Paciente p) throws InterruptedException {
        if (p.esGrave()) {
            gravesFuera++;
        }
        while (boxesLibres == 0 || (!p.esGrave() && gravesFuera > 0)) {
            wait();
        }
        if (p.esGrave()) {
            gravesFuera--;
        }
        boxesLibres--;
        enBox.add(p);
        notifyAll();
        while (!p.estaCurado()) {
            wait();
        }
        boxesLibres++;
        notifyAll();
    }

    /** El médico espera un paciente; null al cerrar. */
    public synchronized Paciente llamar() throws InterruptedException {
        while (enBox.isEmpty() && !cerrado) {
            wait();
        }
        return enBox.poll();
    }

    /** El médico da el alta. */
    public synchronized void alta(Paciente p) {
        p.curar();
        curados++;
        notifyAll();
    }

    /** Fin de la guardia. */
    public synchronized void cerrar() {
        cerrado = true;
        notifyAll();
    }

    /** Pacientes atendidos hasta ahora. */
    public synchronized int getCurados() {
        return curados;
    }
}
