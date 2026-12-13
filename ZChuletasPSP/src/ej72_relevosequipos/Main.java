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
 */
public class Main {
    /** Crea los equipos, da la salida y muestra el podio. */
    public static void main(String[] args) throws InterruptedException {
        Semaphore salida = new Semaphore(0);
        List<String> podio = new ArrayList<>();
        List<Corredor> todos = new ArrayList<>();
        for (String equipo : new String[]{"Rojo", "Azul", "Verde"}) {
            Semaphore[] testigo = new Semaphore[4];
            for (int i = 0; i < 4; i++) {
                testigo[i] = new Semaphore(0);
            }
            for (int i = 0; i < 4; i++) {
                todos.add(new Corredor(equipo, i, testigo, salida, podio));
            }
        }
        todos.forEach(Thread::start);
        salida.release(3); // un permiso para el primero de cada equipo
        for (Corredor c : todos) {
            c.join();
        }
        System.out.println("Podio: " + podio);
    }
}
