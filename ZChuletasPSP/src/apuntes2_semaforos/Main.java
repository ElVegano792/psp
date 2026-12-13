package apuntes2_semaforos;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * APUNTES 2: SEMÁFOROS
 *
 * Un semáforo es un contador de permisos.
 *   new Semaphore(n)        n permisos al empezar
 *   new Semaphore(n, true)  justo: atiende en orden de llegada
 *   acquire()      coge 1 permiso; si no hay, el hilo ESPERA
 *   acquire(k)     espera hasta poder coger k de golpe
 *   release()      devuelve 1 permiso (despierta a quien esperaba)
 *   release(k)     devuelve k
 *   tryAcquire()   no espera: devuelve false si no hay
 *   availablePermits()  cuántos hay ahora (solo para informar)
 *
 * No tiene dueño: un hilo puede hacer acquire y OTRO el release.
 *
 * TRES USOS
 *   1 permiso   -> exclusión mutua (candado)
 *   N permisos  -> aforo
 *   0 permisos  -> señal ("espera a que te avisen")
 */
public class Main {
    /** Ejecuta un ejemplo de cada uso. */
    public static void main(String[] args) throws InterruptedException {
        usoCandado();
        usoAforo();
        usoSenal();
        usoSinEsperar();
    }

    /** 1 permiso: protege una variable compartida. */
    static void usoCandado() throws InterruptedException {
        Contador contador = new Contador();
        ExecutorService pool = Executors.newFixedThreadPool(4);
        for (int i = 0; i < 4; i++) {
            pool.execute(() -> {             // lambda: un Runnable escrito en corto
                try {
                    for (int j = 0; j < 1000; j++) {
                        contador.sumar();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        System.out.println("Candado: " + contador.getValor() + " (debe dar 4000)");
    }

    /** N permisos: como mucho 3 dentro a la vez. */
    static void usoAforo() throws InterruptedException {
        Semaphore aforo = new Semaphore(3, true);
        ExecutorService pool = Executors.newCachedThreadPool();
        for (int i = 1; i <= 6; i++) {
            int id = i; // la lambda necesita una variable que no cambie
            pool.execute(() -> usarRecurso(aforo, id));
        }
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
    }

    /** Patrón de oro: acquire, try, finally con release. */
    static void usarRecurso(Semaphore recurso, int id) {
        try {
            recurso.acquire();          // va FUERA del try: si falla, no hay nada que devolver
            try {
                System.out.println("Entra " + id);
                Thread.sleep(50);
                System.out.println("Sale " + id);
            } finally {
                recurso.release();      // se devuelve pase lo que pase
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** 0 permisos: el main espera a que 3 obreros terminen. */
    static void usoSenal() throws InterruptedException {
        Semaphore terminado = new Semaphore(0);
        for (int i = 1; i <= 3; i++) {
            new Thread(() -> terminado.release()).start(); // cada uno echa 1 permiso
        }
        terminado.acquire(3); // no sigue hasta que haya 3
        System.out.println("Señal: los 3 han avisado");
    }

    /** tryAcquire: si no hay sitio, hace otra cosa en vez de esperar. */
    static void usoSinEsperar() {
        Semaphore plaza = new Semaphore(1);
        System.out.println("Primer intento: " + plaza.tryAcquire());  // true
        System.out.println("Segundo intento: " + plaza.tryAcquire()); // false, y no se queda parado
        plaza.release();
    }
}
