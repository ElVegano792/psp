package apuntes5_recetas;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * APUNTES 5: RECETAS PARA EL EXAMEN
 *
 * PASOS PARA CUALQUIER ENUNCIADO
 *  1) ¿Quiénes actúan?          -> esos son los HILOS
 *  2) ¿Qué comparten?           -> esa es la clase compartida (monitor o semáforo)
 *  3) ¿Cuándo debe esperar uno? -> la condición del while / el acquire
 *  4) ¿Quién le despierta?      -> notifyAll / release
 *  5) ¿Cuándo termina todo?     -> contador, número fijo, tiempo o interrupción
 *  6) Main: crear compartido, crear hilos, arrancar, esperar, imprimir resumen
 *
 * INTERBLOQUEO (deadlock): hilos que se esperan unos a otros para siempre.
 * Se evita cogiendo los cerrojos SIEMPRE en el mismo orden.
 * INANICIÓN: un hilo que nunca llega a entrar. Ayuda el semáforo justo (true).
 * CONDICIÓN DE CARRERA: el resultado depende del orden; falta sincronizar.
 *
 * ERRORES TÍPICOS
 *  - run() en vez de start()          - if en vez de while con wait()
 *  - olvidar notifyAll() o release()  - no hacer join/awaitTermination antes del resumen
 *  - sleep dentro de synchronized     - crear un objeto compartido por cada hilo
 *
 * SI SE QUEDA COLGADO: en Eclipse, mira qué hilo no termina y en qué espera está.
 */
public class Main {
    /** Prueba las tres recetas. */
    public static void main(String[] args) throws InterruptedException {
        terminarPorTiempo();
        darPrioridad();
        terminarDemonio();
    }

    /** RECETA: "el programa dura X segundos". */
    static void terminarPorTiempo() throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        for (int i = 0; i < 2; i++) {
            pool.execute(() -> {
                try {
                    while (!Thread.currentThread().isInterrupted()) {
                        Thread.sleep(20); // si lo interrumpen aquí, salta al catch
                    }
                } catch (InterruptedException e) {
                    System.out.println("Trabajador parado");
                }
            });
        }
        Thread.sleep(200);    // duración de la jornada
        pool.shutdownNow();   // interrumpe a todos (despierta sleep, wait y acquire)
        pool.awaitTermination(1, TimeUnit.SECONDS);
    }

    /** RECETA: "los VIP pasan antes". */
    static void darPrioridad() throws InterruptedException {
        PuertaPrioridad puerta = new PuertaPrioridad();
        ExecutorService pool = Executors.newCachedThreadPool();
        for (int i = 1; i <= 6; i++) {
            boolean vip = i > 3;
            int id = i;
            pool.execute(() -> {
                try {
                    puerta.entrar(vip);
                    System.out.println("Pasa " + id + (vip ? " (VIP)" : ""));
                    Thread.sleep(30);
                    puerta.salir();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
    }

    /** RECETA: un hilo de fondo (reloj, informes) que no impide cerrar el programa. */
    static void terminarDemonio() throws InterruptedException {
        Thread reloj = new Thread(() -> {
            try {
                for (int hora = 1; ; hora++) {
                    Thread.sleep(50);
                    System.out.println("Hora " + hora);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        reloj.setDaemon(true);  // ANTES de start()
        reloj.start();
        Thread.sleep(180);
        System.out.println("Fin: el demonio muere con el programa");
    }
}
