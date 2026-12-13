package apuntes3_monitores;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * APUNTES 3: MONITORES (synchronized, wait, notifyAll)
 *
 * Todo objeto Java tiene un cerrojo. Un método synchronized lo coge al entrar y
 * lo suelta al salir: solo un hilo a la vez dentro de los synchronized del MISMO objeto.
 *
 *   public synchronized void m() { ... }     // cerrojo = this
 *   synchronized (objeto) { ... }            // solo un trozo, con ese objeto
 *
 * wait()      suelta el cerrojo y se duerme hasta que lo avisen
 * notify()    despierta a UNO cualquiera
 * notifyAll() despierta a TODOS (usa este: es el seguro)
 * Solo se pueden llamar teniendo el cerrojo (dentro de synchronized).
 *
 * REGLAS
 *  1) wait() SIEMPRE dentro de while: al despertar hay que volver a comprobar.
 *  2) Después de cambiar algo que otros esperan: notifyAll().
 *  3) No hagas sleep() largos dentro de synchronized: nadie más puede entrar.
 *
 * sleep() NO suelta el cerrojo. wait() SÍ lo suelta.
 */
public class Main {
    /** 5 personas quieren 2 llaves de un probador. */
    public static void main(String[] args) throws InterruptedException {
        Recurso probadores = new Recurso(2);
        ExecutorService pool = Executors.newCachedThreadPool();
        for (int i = 1; i <= 5; i++) {
            pool.execute(new Usuario(i, probadores));
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        System.out.println("Libres al final: " + probadores.getLibres() + " (debe dar 2)");
    }
}
