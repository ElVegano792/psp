package ej80_simulacro_hospital;

/** Hilo de un médico. */
public class Medico extends Thread {
    private final Urgencias urgencias;
    private int atendidos = 0;

    /** Recibe las urgencias. */
    public Medico(Urgencias urgencias) {
        this.urgencias = urgencias;
    }

    /** Atiende hasta el cierre. */
    @Override
    public void run() {
        try {
            Paciente p;
            while ((p = urgencias.llamar()) != null) {
                sleep(p.esGrave() ? 120 : 60);
                urgencias.alta(p);
                atendidos++;
            }
        } catch (InterruptedException e) {
            interrupt();
        }
    }

    /** Pacientes atendidos. */
    public int getAtendidos() {
        return atendidos;
    }
}
