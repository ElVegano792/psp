package ej80_simulacro_hospital;

/** Hilo de un paciente. */
public class Paciente implements Runnable {
    private final boolean grave;
    private final Urgencias urgencias;
    private boolean curado = false;

    /** Recibe su gravedad y las urgencias. */
    public Paciente(boolean grave, Urgencias urgencias) {
        this.grave = grave;
        this.urgencias = urgencias;
    }

    /** Ingresa y espera el alta. */
    @Override
    public void run() {
        try {
            urgencias.ingresar(this);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Indica si es grave. */
    public boolean esGrave() {
        return grave;
    }

    /** Indica si ya tiene el alta. */
    public boolean estaCurado() {
        return curado;
    }

    /** Marca el alta (se llama desde el monitor). */
    public void curar() {
        curado = true;
    }
}
