package ej53_vacunacion;

import java.util.concurrent.Semaphore;

/** Datos de un paciente en la cola y el semáforo con el que se le avisa. */
public class Ficha {

    public final int numero;
    public final Semaphore atendido = new Semaphore(0);

    /** Crea la ficha de un paciente. */
    public Ficha(int numero) {
        this.numero = numero;
    }
}
