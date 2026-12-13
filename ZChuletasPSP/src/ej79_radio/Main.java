package ej79_radio;

import java.util.ArrayList;
import java.util.List;

/**
 * EL CONCURSO DE LA RADIO
 *
 *  - 6 oyentes intentan llamar. Solo las 3 primeras llamadas entran.
 *  - El locutor espera a tener las 3, les pregunta y gana quien responda antes.
 *  - Se juegan 3 rondas y queremos el marcador.
 */
public class Main {
    /** Juega las rondas, creando hilos nuevos en cada una. */
    public static void main(String[] args) throws InterruptedException {
        int[] puntos = new int[6];
        for (int ronda = 1; ronda <= 3; ronda++) {
            Programa programa = new Programa();
            List<Thread> oyentes = new ArrayList<>();
            for (int i = 0; i < 6; i++) {
                oyentes.add(new Thread(new Oyente(i, programa)));
            }
            oyentes.forEach(Thread::start);
            programa.preguntar();
            for (Thread t : oyentes) {
                t.join(); // un hilo terminado no se puede volver a arrancar
            }
            puntos[programa.getGanador()]++;
            System.out.println("Ronda " + ronda + ": gana el oyente " + (programa.getGanador() + 1));
        }
        System.out.println("Marcador: " + java.util.Arrays.toString(puntos));
    }
}
