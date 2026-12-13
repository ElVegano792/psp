package ej80_simulacro_hospital;

/** Contador de horas. */
public class Reloj extends Thread {
    private final Urgencias urgencias;

    /** Recibe las urgencias. */
    public Reloj(Urgencias urgencias) {
        this.urgencias = urgencias;
    }

    /** Un parte cada hora hasta que lo interrumpen. */
    @Override
    public void run() {
        try {
            for (int hora = 1; !isInterrupted(); hora++) {
                sleep(250);
                System.out.println("Hora " + hora + ": atendidos " + urgencias.getCurados());
            }
        } catch (InterruptedException e) {
            interrupt();
        }
    }
}
