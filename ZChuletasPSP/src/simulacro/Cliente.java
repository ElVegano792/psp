package simulacro;

public class Cliente extends Thread {
    // 1) el mostrador, igual que en Cocinero
	private Mostrador mostrador;
    // 2) el constructor, igual que en Cocinero
    public Cliente (Mostrador mostrador) {
        this.mostrador = mostrador;
    }

    @Override
    public void run() {
        try {
            // 3) coger una hamburguesa (una línea, sin while)
        	mostrador.coger();
        } catch (InterruptedException e) {
            interrupt();
        }
    }
}