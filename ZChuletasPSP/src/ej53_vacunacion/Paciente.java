package ej53_vacunacion;

/** Hilo de un paciente. */
public class Paciente implements Runnable {

    private final Ficha ficha;
    private final Centro centro;

    /** Recibe su número y el centro. */
    public Paciente(int numero, Centro centro) {
        this.ficha = new Ficha(numero);
        this.centro = centro;
    }

    /** Entra, hace cola y espera a que le digan que ha terminado. */
    @Override
    public void run() {
        try {
            centro.entrar(ficha);
            ficha.atendido.acquire();
            System.out.println("Paciente " + ficha.numero + " se marcha");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
