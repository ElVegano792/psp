package ej53_vacunacion;

/** Hilo que atiende pacientes hasta que lo interrumpen. */
public class Enfermera implements Runnable {

    private final int numero;
    private final Centro centro;
    private int vacunados = 0;

    /** Recibe su número y el centro. */
    public Enfermera(int numero, Centro centro) {
        this.numero = numero;
        this.centro = centro;
    }

    /** Bucle sin fin: termina con la interrupción de shutdownNow(). */
    @Override
    public void run() {
        try {
            while (true) {
                Ficha ficha = centro.llamar();
                if (centro.cogerDosis()) {
                    Thread.sleep(40 + (int) (Math.random() * 50));
                    vacunados++;
                }
                ficha.atendido.release();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // fin de la jornada
        }
    }

    /** Devuelve el número de enfermera. */
    public int getNumero() {
        return numero;
    }

    /** Devuelve las vacunas puestas. */
    public int getVacunados() {
        return vacunados;
    }
}
