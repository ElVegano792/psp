package examenHilos;

public class Medico extends Thread{
	
	private Triaje triaje;
	private String especialidad;
	
	public Medico(Triaje t, String e) {
		
		this.triaje = t;
		this.especialidad = e;
		
	}
	
	@Override
	public void run() {
		try {
			int tiempoTratar = (100 + (int) (Math.random() * 201));
		Paciente p;
		while((p = triaje.llamar())!=null) {
			sleep(tiempoTratar);
			triaje.alta(p);
			
		}
		} catch(Exception e) {
			System.out.println("Error: " + e.getMessage());
			interrupt();
		}
	}

	public String getEspecialidad() {
		return this.especialidad;
	}
	
}
