package ej53_vacunacion;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

/** Recurso compartido: sala de espera, cola y nevera. */
public class Centro {

    private final Semaphore sillas;
    private final Semaphore dosis;
    private final Semaphore enCola = new Semaphore(0);
    private final BlockingQueue<Ficha> cola = new LinkedBlockingQueue<>(); // segura entre hilos
    private final AtomicInteger sinVacunar = new AtomicInteger();

    /** Recibe el aforo de la sala y las dosis disponibles. */
    public Centro(int aforo, int numeroDosis) {
        sillas = new Semaphore(aforo, true);
        dosis = new Semaphore(numeroDosis);
    }

    /** El paciente entra en la sala y se pone en la cola. */
    public void entrar(Ficha ficha) throws InterruptedException {
        sillas.acquire();
        cola.add(ficha);
        enCola.release();
    }

    /** La enfermera espera al siguiente paciente y libera su silla. */
    public Ficha llamar() throws InterruptedException {
        enCola.acquire();
        Ficha ficha = cola.remove();
        sillas.release();
        return ficha;
    }

    /** Coge una dosis sin esperar; false si no quedan. */
    public boolean cogerDosis() {
        boolean hay = dosis.tryAcquire();
        if (!hay) {
            sinVacunar.incrementAndGet();
        }
        return hay;
    }

    /** Devuelve cuántos se han ido sin vacuna. */
    public int getSinVacunar() {
        return sinVacunar.get();
    }
}
