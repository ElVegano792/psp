package ej72_relevosequipos;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;

/**
 * OLIMPIADAS DEL INSTITUTO
 *
 *  - Corren 3 equipos de 4 relevistas.
 *  - Todos los equipos salen a la vez; dentro de un equipo, cada corredor espera
 *    el testigo del anterior. Cada tramo dura de 50 a 100 ms.
 *  - Queremos el podio.
 *
 * IDEA CLAVE: un semáforo que empieza en 0 sirve de "señal". Quien hace acquire()
 * se queda dormido hasta que OTRO hilo hace release().
 */
public class Main {
    /** Crea los equipos, da la salida y muestra el podio. */
    public static void main(String[] args) throws InterruptedException {
        // Semáforo de salida, con 0 permisos: los primeros corredores tendrán que esperar aquí.
        Semaphore salida = new Semaphore(0);
        // Lista donde cada equipo se apunta al llegar; el orden de la lista es el orden de llegada.
        List<String> podio = new ArrayList<>();
        // Guardamos los 12 hilos para poder arrancarlos y esperarlos.
        List<Corredor> todos = new ArrayList<>();

        // Una vuelta de este bucle por cada equipo.
        for (String equipo : new String[]{"Rojo", "Azul", "Verde"}) {
            // Cada equipo tiene SUS 4 semáforos: testigo[i] es donde espera el corredor i.
            Semaphore[] testigo = new Semaphore[4];
            for (int i = 0; i < 4; i++) {
                testigo[i] = new Semaphore(0); // empiezan sin permisos: nadie puede pasar todavía
            }
            // Los 4 corredores del equipo comparten el mismo array de testigos.
            for (int i = 0; i < 4; i++) {
                todos.add(new Corredor(equipo, i, testigo, salida, podio));
            }
        }

        // Arranca los 12 hilos. Todos se quedan dormidos enseguida en algún acquire().
        todos.forEach(Thread::start);

        // ¡Pistoletazo! Pone 3 permisos: despiertan los 3 corredores de posición 0 (uno por equipo).
        salida.release(3);

        // El main espera a que terminen los 12 antes de imprimir el podio.
        for (Corredor c : todos) {
            c.join();
        }
        System.out.println("Podio: " + podio);
    }
}
