package examenHilos;

import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {

	public static void main(String[] args) throws InterruptedException {
		
		Triaje triaje = new Triaje(3);
		Medico m1 = new Medico(triaje,"Medicina General");
		Medico m2 = new Medico(triaje,"Traumatología");
		Medico m3 = new Medico(triaje,"Cardiología");
		m1.start();
		m2.start();
		m3.start();
		
		ExecutorService pacientes = Executors.newCachedThreadPool();
		System.out.println("SOY TRIAJE Y tenemos los siguientes pacientes para tratar");
		for(int i = 1;i<21;i++) {
			int gravedad = (1 + (int) (Math.random() * 5));
			
			int idEspecialidad = (1 + (int) (Math.random() * 3));
			String especialidad = "";
			
			if(idEspecialidad == 1) {
				especialidad = "Medicina General";
			} else if(idEspecialidad == 2) {
				especialidad = "Traumatologia";
			} else if(idEspecialidad == 3) {
				especialidad = "Cardiologia";
			}
			
			pacientes.execute(new Paciente(gravedad,triaje));
			System.out.println("Paciente "+ i + " - " + especialidad + " - " + gravedad);
		}
		
		System.out.println("--------------------------------------------");
		System.out.println("Soy el equipo médico de " + m1.getEspecialidad() + " y me pongo a atender pacientes\n (" + Instant.now() + ")");
		System.out.println("--------------------------------------------");
		System.out.println("Soy el equipo médico de " + m2.getEspecialidad() + " y me pongo a a tender pacientes\n (" + Instant.now() + ")");
		System.out.println("--------------------------------------------");
		System.out.println("Soy el equipo médico de " + m3.getEspecialidad() + " y me pongo a a tender pacientes\n (" + Instant.now() + ")");
		
		
		
		pacientes.shutdown();
		triaje.cerrar();
		
		m1.join();
		m2.join();
		m3.join();
		
		System.out.println("TRIAJE => hemos acabado con los pacientes.");
	}

}
