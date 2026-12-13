package ej57_pizzeria;

import java.util.concurrent.Semaphore;

/**
 * Recurso compartido. No guarda las pizzas: solo cuenta huecos y pizzas,
 * y para contar bastan dos semáforos.
 * En todo momento: huecos libres + pizzas dentro = 4 (salvo en mitad de una operación).
 */
public class Horno {
    private final Semaphore libres;                    // permisos = huecos vacíos
    private final Semaphore dentro = new Semaphore(0); // permisos = pizzas dentro (al principio ninguna)

    /** Recibe la capacidad. */
    public Horno(int capacidad) {
        libres = new Semaphore(capacidad); // al empezar, todo son huecos
    }

    /** Mete una pizza (lo llaman los pizzeros). */
    public void meter() throws InterruptedException {
        libres.acquire();  // cojo un hueco; si hay 0 (horno lleno), el pizzero se duerme aquí
        dentro.release();  // ya hay una pizza más: si el hornero dormía en sacar(), despierta
    }

    /** Saca una pizza (lo llama el hornero). */
    public void sacar() throws InterruptedException {
        dentro.acquire();  // cojo una pizza; si hay 0 (horno vacío), el hornero se duerme aquí
        libres.release();  // queda un hueco: si un pizzero dormía en meter(), despierta
    }
}
