package ej53_vacunacion;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * CAMPAÑA DE VACUNACIÓN
 *
 * Un centro de salud quiere simular una mañana de vacunación de la gripe.
 *
 *  - Hay 3 enfermeras, cada una en su consulta.
 *  - Acuden 24 pacientes. En la sala de espera caben 8; el resto espera en la calle.
 *  - Cuando una enfermera queda libre avisa y pasa un paciente de la sala.
 *  - Vacunar lleva de 40 a 90 ms.
 *  - El paciente no se marcha hasta que la enfermera le dice que ha terminado.
 *  - La nevera tiene 20 dosis: quien llegue a la consulta sin dosis se va sin vacuna.
 *  - Queremos saber cuántos pone cada enfermera y cuántos quedan sin vacunar.
 *
 * ESTILO: cada paciente lleva su propia "ficha" con un semáforo para avisarle,
 * y la cola usa una estructura concurrente de Java.
 */
public class Main {

    /** Abre el centro, manda a los pacientes y cierra. */
    public static void main(String[] args) throws InterruptedException {
        Centro centro = new Centro(8, 20);
        Enfermera[] enfermeras = {new Enfermera(1, centro), new Enfermera(2, centro), new Enfermera(3, centro)};
        ExecutorService personal = Executors.newFixedThreadPool(3);
        for (Enfermera e : enfermeras) {
            personal.execute(e);
        }
        ExecutorService pacientes = Executors.newCachedThreadPool();
        for (int i = 1; i <= 24; i++) {
            pacientes.execute(new Paciente(i, centro));
        }
        pacientes.shutdown();
        pacientes.awaitTermination(1, TimeUnit.MINUTES);
        personal.shutdownNow(); // ya no quedan pacientes: se interrumpe a las enfermeras
        personal.awaitTermination(5, TimeUnit.SECONDS);
        for (Enfermera e : enfermeras) {
            System.out.println("Enfermera " + e.getNumero() + ": " + e.getVacunados());
        }
        System.out.println("Sin vacunar: " + centro.getSinVacunar());
    }
}
