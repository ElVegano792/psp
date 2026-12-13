package ej55_museo;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * LA NOCHE DE LOS MUSEOS
 *
 * El Prado abre de noche y necesita controlar las visitas.
 *
 *  - Llegan 30 visitantes. En el museo caben 8 a la vez.
 *  - Dentro, todos quieren ver "Las Meninas", pero delante del cuadro solo caben 3.
 *  - El restaurador revisa el cuadro 3 veces. Para hacerlo no puede haber nadie
 *    delante y, mientras está esperando, no se acerca nadie más.
 *  - Ver el cuadro lleva de 20 a 50 ms y revisarlo 60 ms.
 *  - Queremos saber el máximo de personas en el museo y delante del cuadro.
 *
 * ESTILO: las dos herramientas a la vez. Semáforo para el aforo (solo contar) y
 * monitor para el cuadro (tiene una condición más complicada).
 */
public class Main {

    /** Abre el museo y muestra los máximos. */
    public static void main(String[] args) throws InterruptedException {
        Museo museo = new Museo(8);
        Cuadro cuadro = new Cuadro(3);
        List<Runnable> tareas = new ArrayList<>();
        for (int i = 0; i < 30; i++) {
            tareas.add(new Visitante(museo, cuadro));
        }
        tareas.add(new Restaurador(cuadro));
        ExecutorService pool = Executors.newFixedThreadPool(tareas.size());
        tareas.forEach(pool::execute);
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        System.out.println("Máximo en el museo: " + museo.getMaximo() + " (tope 8)");
        System.out.println("Máximo ante el cuadro: " + cuadro.getMaximo() + " (tope 3)");
        System.out.println("Revisiones: " + cuadro.getRevisiones());
    }
}
