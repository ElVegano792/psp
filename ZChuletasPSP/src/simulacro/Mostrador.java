package simulacro;

public class Mostrador {
    private int normales = 0;
    private int maxNormales = 4;

    public synchronized void poner() throws InterruptedException {
        while (normales == maxNormales) {
            wait();
        }
        normales++;
        notifyAll();
    }

    public synchronized void coger() throws InterruptedException {
    	while (normales == 0) {
            wait();
        }
        normales--;
        notifyAll();
    	
    }
}