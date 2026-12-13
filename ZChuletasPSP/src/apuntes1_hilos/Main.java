package apuntes1_hilos;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * APUNTES 1: HILOS
 *
 * PROCESO: un programa en ejecución, con su propia memoria.
 * HILO (thread): una línea de ejecución DENTRO de un proceso. Los hilos de un
 * proceso COMPARTEN memoria: por eso se pueden pisar y hay que sincronizarlos.
 *
 * DOS FORMAS DE CREAR UN HILO
 *  a) class X extends Thread        -> new X().start();
 *  b) class Y implements Runnable   -> new Thread(new Y()).start();
 *     (mejor la b: la clase aún puede heredar de otra y sirve en un ExecutorService)
 *
 * start() crea un hilo nuevo y ese hilo ejecuta run().
 * run() llamado a mano NO crea ningún hilo: es un método normal. ¡Error típico!
 *
 * ESTADOS: NEW -> RUNNABLE -> (BLOCKED / WAITING / TIMED_WAITING) -> TERMINATED
 *  - BLOCKED: esperando entrar en un synchronized.
 *  - WAITING: en wait(), join() o acquire().
 *  - TIMED_WAITING: en sleep() o en una espera con tiempo máximo.
 * Un hilo TERMINATED no se puede volver a arrancar.
 *
 * El orden en que se ejecutan los hilos NO está garantizado.
 */
public class Main {
    /** Muestra las tres formas de lanzar hilos, una detrás de otra. */
    public static void main(String[] args) throws InterruptedException {
        conThread();
        conRunnable();
        conExecutor();
        System.out.println("Fin del programa");
    }

    /** Forma a) heredando de Thread. */
    static void conThread() throws InterruptedException {
        HiloThread hilo = new HiloThread("A");   // estado NEW: creado, sin arrancar
        hilo.setPriority(Thread.MAX_PRIORITY);   // 1 a 10. Es solo una SUGERENCIA al sistema
        hilo.start();                            // ahora sí empieza a ejecutarse
        hilo.join();                             // el main espera aquí a que termine
    }

    /** Forma b) pasando un Runnable a un Thread. */
    static void conRunnable() throws InterruptedException {
        Thread t1 = new Thread(new TareaRunnable("B1"));
        Thread t2 = new Thread(new TareaRunnable("B2"));
        t1.start();   // primero arrancamos TODOS...
        t2.start();
        t1.join();    // ...y después esperamos. Si haces start-join, start-join, van de uno en uno.
        t2.join();
    }

    /** Forma c) ExecutorService: un grupo de hilos que ejecuta tareas. */
    static void conExecutor() throws InterruptedException {
        // newFixedThreadPool(2): solo 2 hilos; las tareas sobrantes esperan en cola.
        // newCachedThreadPool(): crea los hilos que hagan falta.
        // OJO: si las tareas se esperan unas a otras, el fijo pequeño puede bloquearse.
        ExecutorService pool = Executors.newFixedThreadPool(2);
        for (int i = 1; i <= 4; i++) {
            pool.execute(new TareaRunnable("C" + i));
        }
        pool.shutdown();                               // no admite más tareas; acaba las que tiene
        if (!pool.awaitTermination(5, TimeUnit.SECONDS)) { // espera como máximo 5 s
            pool.shutdownNow();                        // interrumpe a los que sigan
        }
    }
}
