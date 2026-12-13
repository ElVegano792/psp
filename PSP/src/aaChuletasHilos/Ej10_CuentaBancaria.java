package aaChuletasHilos;

import java.util.*;
import java.util.concurrent.*;

/**
 * ENUNCIADO
 *
 * Una cuenta empieza con 100 euros y admite como máximo 1000. 3 personas ingresan (10
 * veces, de 50 a 200 euros) y 3 retiran (8 veces, de 50 a 200). Quien retira espera si no
 * hay saldo suficiente y quien ingresa espera si se superaría el máximo. Si ya no puede
 * llegar más dinero (o no habrá más retiradas) se abandona la operación. Comprueba que las
 * cuentas cuadran.
 *
 * CLAVES: monitor con condición por CANTIDAD y doble condición de salida para no quedarse
 * colgado.
 */
public class Ej10_CuentaBancaria {

    /** MONITOR: la cuenta. */
    static class Cuenta {
        int saldo = 100;
        int ingresado = 0;
        int retirado = 0;
        private int ingresadores = 3;
        private int retiradores = 3;

        /** Ingresa cuando quepa. Devuelve false si ya nadie va a retirar. */
        synchronized boolean ingresar(int euros) throws InterruptedException {
            while (saldo + euros > 1000 && retiradores > 0) {
                wait();
            }
            if (saldo + euros > 1000) {
                return false;
            }
            saldo += euros;
            ingresado += euros;
            notifyAll();
            return true;
        }

        /** Retira cuando haya saldo. Devuelve false si ya nadie va a ingresar. */
        synchronized boolean retirar(int euros) throws InterruptedException {
            while (saldo < euros && ingresadores > 0) {
                wait();
            }
            if (saldo < euros) {
                return false;
            }
            saldo -= euros;
            retirado += euros;
            notifyAll();
            return true;
        }

        /** Avisa de que una persona (ingresadora o no) ha terminado. */
        synchronized void terminar(boolean ingresaba) {
            if (ingresaba) {
                ingresadores--;
            } else {
                retiradores--;
            }
            notifyAll();
        }
    }

    /** HILO: una persona que ingresa o que retira. */
    static class Persona implements Runnable {
        private final Cuenta cuenta;
        private final boolean ingresa;

        /** Recibe la cuenta y su papel. */
        Persona(Cuenta cuenta, boolean ingresa) {
            this.cuenta = cuenta;
            this.ingresa = ingresa;
        }

        /** Hace sus operaciones. */
        @Override
        public void run() {
            try {
                int veces = ingresa ? 10 : 8;
                for (int i = 0; i < veces; i++) {
                    dormir(10, 40);
                    int euros = ThreadLocalRandom.current().nextInt(50, 201);
                    boolean hecho = ingresa ? cuenta.ingresar(euros) : cuenta.retirar(euros);
                    if (!hecho) {
                        break;
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                cuenta.terminar(ingresa);
            }
        }
    }

    /** Lanza las 6 personas y cuadra la cuenta. */
    public static void main(String[] args) throws InterruptedException {
        Cuenta c = new Cuenta();
        List<Runnable> tareas = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            tareas.add(new Persona(c, true));
            tareas.add(new Persona(c, false));
        }
        ejecutar(tareas);
        System.out.println("Ingresado " + c.ingresado + ", retirado " + c.retirado + ", saldo " + c.saldo);
        System.out.println("Cuadra: " + (100 + c.ingresado - c.retirado == c.saldo));
    }

    /** Duerme el hilo actual un tiempo aleatorio entre min y max milisegundos. */
    private static void dormir(int min, int max) throws InterruptedException {
        Thread.sleep(ThreadLocalRandom.current().nextInt(min, max + 1));
    }

    /** Lanza cada tarea en un hilo del pool y espera a que terminen todas. */
    private static void ejecutar(List<Runnable> tareas) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(tareas.size());
        tareas.forEach(pool::execute);
        pool.shutdown(); // no admite más tareas, pero deja acabar las lanzadas
        if (!pool.awaitTermination(1, TimeUnit.MINUTES)) {
            pool.shutdownNow();
            System.out.println("AVISO: algún hilo se ha quedado bloqueado");
        }
    }
}
