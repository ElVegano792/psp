package examenHilos;

public class Paciente implements Runnable{
	
	private int gravedad;
	private Triaje triaje;
	private boolean curado = false;
	
	
	public Paciente(int gravedad, Triaje triaje) {
		
		this.gravedad = gravedad;
		this.triaje = triaje;
		
	}
	
	@Override
	public void run() {
		
		try {
			triaje.ingresar(this);
		} catch(Exception e) {
			Thread.currentThread().interrupt();
		}
		
	}
	
	public boolean estaCurado() {
		return curado;
	}
	
	public void curar() {
		curado = true;
	}
	
	public int getGravedad() {
		return this.gravedad;
	}
	
}
