package ej73_drones;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * REPARTO CON DRONES
 *
 *  - Una empresa tiene 5 drones pero solo 2 cargadores.
 *  - Hay 20 paquetes. Cada dron coge un paquete, lo reparte (40 a 80 ms)
 *    y después de cada 2 repartos debe recargar (60 ms).
 *  - Queremos los paquetes de cada dron y las recargas.
 *
 * IDEA CLAVE: synchronized para el contador de paquetes y un semáforo de 2 permisos
 * para los cargadores.
 */
public class Main {
    /** Lanza los drones. */
    public static void main(String[] args) throws InterruptedException {
        // La base guarda lo compartido: 20 paquetes y 2 cargadores.
        Base base = new Base(20, 2);
        // Guardamos los drones para preguntarles al final cuánto repartió cada uno.
        List<Dron> drones = new ArrayList<>();
        // Un "pool" con 5 hilos fijos: él crea y arranca los hilos por nosotros.
        ExecutorService pool = Executors.newFixedThreadPool(5);
        for (int i = 1; i <= 5; i++) {
            Dron d = new Dron(i, base);
            drones.add(d);
            pool.execute(d); // un hilo del pool ejecuta el run() de este dron
        }
        pool.shutdown();                          // ya no se aceptan tareas nuevas
        pool.awaitTermination(1, TimeUnit.MINUTES); // el main espera a que acaben (como un join)
        drones.forEach(d -> System.out.println("Dron " + d.getId() + ": " + d.getRepartos()));
        System.out.println("Recargas: " + base.getRecargas());
    }
}
