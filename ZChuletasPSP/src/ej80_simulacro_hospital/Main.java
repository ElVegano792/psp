package ej80_simulacro_hospital;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * SIMULACRO FINAL: GUARDIA DE NOCHE
 *
 *  - Las ambulancias traen pacientes (uno cada 30 a 70 ms) durante 2 segundos.
 *    1 de cada 3 es grave.
 *  - En boxes caben 4 pacientes. Los graves pasan antes.
 *  - Ya en el box, el paciente espera a que uno de los 2 médicos lo atienda
 *    (60 ms, o 120 si es grave) y luego deja el box libre.
 *  - Pasado el tiempo no llegan más, pero se atiende a todos los que están.
 *  - 1 hora = 250 ms: queremos un parte cada hora y el total por médico.
 *  - El contador debe tener la máxima prioridad.
 */
public class Main {
    /** Dirige la guardia: admite pacientes, informa y cierra. */
    public static void main(String[] args) throws InterruptedException {
        Urgencias urgencias = new Urgencias(4);
        Medico m1 = new Medico(urgencias);
        Medico m2 = new Medico(urgencias);
        Medico m3 = new Medico(urgencias);
        m1.start();
        m2.start();
        m3.start();
        Reloj reloj = new Reloj(urgencias);
        reloj.setPriority(Thread.MAX_PRIORITY);
        reloj.start();

        ExecutorService pacientes = Executors.newCachedThreadPool();
        long fin = System.currentTimeMillis() + 2000;
        int llegados = 0;
        while (System.currentTimeMillis() < fin) {
            Thread.sleep(30 + (int) (Math.random() * 40));
            llegados++;
            pacientes.execute(new Paciente(llegados % 3 == 0, urgencias));
        }
        pacientes.shutdown();
        pacientes.awaitTermination(1, TimeUnit.MINUTES);
        urgencias.cerrar();
        reloj.interrupt();
        m1.join();
        m2.join();
        m3.join();
        reloj.join();
        System.out.println("Llegados: " + llegados);
        System.out.println("Médico 1: " + m1.getAtendidos() + ", médico 2: " + m2.getAtendidos()+ ", médico 3: " + m3.getAtendidos());
        System.out.println("Cuadra: " + (llegados == m1.getAtendidos() + m2.getAtendidos()));
    }
}
