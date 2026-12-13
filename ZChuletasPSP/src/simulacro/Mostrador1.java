package simulacro;

public class Mostrador1 {
	
	private int numHaburguesas = 0;
	private int maxHamburguesas = 6;
	
	public synchronized void poner() throws InterruptedException{
		
		while(numHaburguesas == maxHamburguesas) {
			wait();
		}
		numHaburguesas++;
		notifyAll();
	}
	
	public synchronized void coger() throws InterruptedException{
		
		while(numHaburguesas == 0) {
			wait();
		}
		numHaburguesas--;
		notifyAll();
	}
	
}
