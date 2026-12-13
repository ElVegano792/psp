package ej54_juguetes;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * LA NOCHE DE REYES
 *
 * La fábrica de juguetes solo tiene una noche para preparar los regalos.
 *
 *  - 3 pajes fabrican juguetes (de 30 a 70 ms) y los dejan en un saco donde caben 10.
 *  - 3 reyes cogen juguetes del saco de uno en uno y los reparten (de 50 a 120 ms).
 *  - La noche dura 8 horas (1 hora = 250 ms). Al amanecer TODOS paran al momento,
 *    estén haciendo lo que estén haciendo.
 *  - Queremos ver cada hora cuántos se han entregado y, al final, cuántos ha
 *    fabricado cada paje, cuántos ha entregado cada rey y cuántos quedan en el saco.
 *
 * ESTILO: no hay banderas de fin. shutdownNow() interrumpe a todos, tanto si están
 * en sleep() como en wait(), y cada hilo sale por el catch.
 */
public class Main {

    /** Lanza pajes y reyes, hace de reloj y al amanecer los interrumpe. */
    public static void main(String[] args) throws InterruptedException {
        Saco saco = new Saco(10);
        Paje[] pajes = {new Paje(saco), new Paje(saco), new Paje(saco)};
        Rey[] reyes = {new Rey("Melchor", saco), new Rey("Gaspar", saco), new Rey("Baltasar", saco)};
        ExecutorService pool = Executors.newFixedThreadPool(6);
        for (Paje paje : pajes) {
            pool.execute(paje);
        }
        for (Rey rey : reyes) {
            pool.execute(rey);
        }
        pasarLaNoche(reyes);
        pool.shutdownNow();
        pool.awaitTermination(5, TimeUnit.SECONDS);
        informar(pajes, reyes, saco);
    }

    /** El hilo principal actúa de contador de horas. */
    private static void pasarLaNoche(Rey[] reyes) throws InterruptedException {
        Thread.currentThread().setPriority(Thread.MAX_PRIORITY);
        for (int hora = 1; hora <= 8; hora++) {
            Thread.sleep(250);
            int total = 0;
            for (Rey rey : reyes) {
                total += rey.getEntregados();
            }
            System.out.println("Hora " + hora + ": entregados " + total);
        }
    }

    /** Muestra el balance final. */
    private static void informar(Paje[] pajes, Rey[] reyes, Saco saco) {
        for (int i = 0; i < pajes.length; i++) {
            System.out.println("Paje " + (i + 1) + " fabricó " + pajes[i].getFabricados());
        }
        for (Rey rey : reyes) {
            System.out.println(rey.getNombre() + " entregó " + rey.getEntregados());
        }
        System.out.println("En el saco quedan " + saco.cuantos());
    }
}
