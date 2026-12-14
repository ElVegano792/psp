package examenHilos;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Queue;

public class Triaje {
	
	private int boxesLibres;
	private boolean cerrado = false;
	HashMap<String, Integer> curados = new HashMap<>();
//	private ArrayList<Paciente> enBox = new ArrayList<>();
	private Queue<Paciente> enBox = new ArrayDeque<>();
	
	public Triaje(int boxes) {
		boxesLibres = boxes;
	}
	
    public synchronized void ingresar(Paciente p) throws InterruptedException {

        while (boxesLibres == 0) {
            wait();
            System.out.println("TRIAJE => No hay box libre. ME ESPERO");
        }
        boxesLibres--;
        enBox.add(p);
        notifyAll();
        while (!p.estaCurado()) {
            wait();
        }
    	
        boxesLibres++;
        notifyAll();
    }
	
    public synchronized Paciente llamar() throws InterruptedException {
//    	Paciente p;
    	while(!cerrado && enBox.isEmpty()) {
    		wait();
    	}
//    	return enBox.getFirst();
    	return enBox.poll();
    	
    }
    
    public synchronized void alta(Paciente p) {
    	p.curar();
    	System.out.println("Paciente dado de alta.");
    	notifyAll();
    }
    
    public synchronized void cerrar() {
    	cerrado = true;
    	notifyAll();
    }
    
}
